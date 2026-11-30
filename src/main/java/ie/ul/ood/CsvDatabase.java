package ie.ul.ood;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * A typed CSV store with a header and a unique record ID.
 *
 * @param <T> type of record stored in the file
 */
public interface CsvDatabase<T> {
    /** {@return the absolute, normalised path of the CSV file} */
    Path file();
    /**
     * Reads and validates the file's header and records.
     *
     * @return an unmodifiable list in file order, empty if the CSV does not exist
     * @throws IOException if the file cannot be read or contains invalid data
     */
    List<T> loadAll() throws IOException;
    /**
     * Replaces the file with the supplied records.
     *
     * @param records records to write, in order
     * @throws IOException if a key is blank or duplicated, or the file cannot be replaced
     */
    void saveAll(List<T> records) throws IOException;
    /**
     * Looks up a record by its exact ID.
     *
     * @param id record ID to find
     * @return the record, or an empty value if there is no match
     * @throws IOException if the file cannot be read or contains invalid data
     */
    Optional<T> findById(String id) throws IOException;
    /**
     * Adds a new record to the store.
     *
     * @param record record to add
     * @throws IOException if a key is blank or duplicated, or the store cannot be read or updated
     */
    void add(T record) throws IOException;
    /**
     * Decodes one CSV record.
     *
     * @param row CSV fields for one record, without the header
     * @return the decoded record
     * @throws IOException if the row is malformed or cannot be decoded
     */
    T parse(String row) throws IOException;
    /**
     * Encodes one record as CSV, quoting fields when needed.
     *
     * @param record record to encode
     * @return the CSV row without a trailing line break
     * @throws IllegalArgumentException if the codec returns the wrong number of fields
     */
    String format(T record);

    /**
     * Configures a file-backed store with a unique record ID.
     *
     * @param <T> type of record stored
     * @param file path of the CSV file
     * @param header distinct column names in CSV order
     * @param id function that returns a record's ID
     * @param codec converter between records and CSV fields
     * @return the configured store
     */
    static <T> CsvDatabase<T> open(Path file, List<String> header,
                                  Function<T, String> id, RowCodec<T> codec) {
        return open(file, header, id, List.of(), codec);
    }

    /**
     * Configures a file-backed store with a unique record ID and extra unique keys.
     *
     * @param <T> type of record stored
     * @param file path of the CSV file
     * @param header distinct column names in CSV order
     * @param id function that returns a record's ID
     * @param uniqueKeys functions that return additional keys to check for uniqueness
     * @param codec converter between records and CSV fields
     * @return the configured store
     */
    static <T> CsvDatabase<T> open(Path file, List<String> header,
                                  Function<T, String> id, List<Function<T, String>> uniqueKeys,
                                  RowCodec<T> codec) {
        return new FileCsvDatabase<>(file, header, id, uniqueKeys, codec);
    }

    /**
     * Converts between a Java record value and its CSV fields.
     *
     * @param <T> type of record being converted
     */
    interface RowCodec<T> {
        /**
         * Builds a record from the parsed fields.
         *
         * @param fields field values in header order
         * @return the decoded record
         */
        T decode(List<String> fields);
        /**
         * Converts a record to field values before CSV quoting.
         *
         * @param record record to convert
         * @return non-null field values in header order
         */
        List<String> encode(T record);
    }
}

final class FileCsvDatabase<T> implements CsvDatabase<T> {
    private final Path file;
    private final List<String> header;
    private final List<Function<T, String>> keys;
    private final RowCodec<T> codec;

    FileCsvDatabase(Path file, List<String> header, Function<T, String> id,
                    List<Function<T, String>> uniqueKeys, RowCodec<T> codec) {
        this.file = Objects.requireNonNull(file, "file").toAbsolutePath().normalize();
        this.header = List.copyOf(header);
        this.codec = Objects.requireNonNull(codec, "codec");
        List<Function<T, String>> allKeys = new ArrayList<>();
        allKeys.add(id);
        allKeys.addAll(uniqueKeys);
        this.keys = List.copyOf(allKeys);
        if (this.file.getFileName() == null || this.header.isEmpty()
                || this.header.stream().anyMatch(String::isBlank)
                || new HashSet<>(this.header).size() != this.header.size()) {
            throw new IllegalArgumentException("The store needs a file and distinct CSV column names.");
        }
    }

    @Override
    public Path file() {
        return file;
    }

    @Override
    public List<T> loadAll() throws IOException {
        String content;
        try {
            content = Files.readString(file, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            return List.of();
        }
        if (content.startsWith("\uFEFF")) {
            content = content.substring(1);
        }
        List<List<String>> rows = new CsvReader(content).readRows();
        if (rows.isEmpty() || !header.equals(rows.getFirst())) {
            throw new IOException("CSV header does not match " + file.getFileName() + ".");
        }
        List<T> records = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            records.add(decode(rows.get(i), i + 1));
        }
        checkUnique(records);
        return List.copyOf(records);
    }

    @Override
    public Optional<T> findById(String id) throws IOException {
        Objects.requireNonNull(id, "id");
        return loadAll().stream().filter(record -> id.equals(keys.getFirst().apply(record))).findFirst();
    }

    @Override
    public void saveAll(List<T> records) throws IOException {
        List<T> snapshot = List.copyOf(records);
        writeLocked(file, () -> replaceFile(snapshot));
    }

    @Override
    public void add(T record) throws IOException {
        Objects.requireNonNull(record, "record");
        writeLocked(file, () -> {
            List<T> records = new ArrayList<>(loadAll());
            records.add(record);
            replaceFile(records);
        });
    }

    @Override
    public T parse(String row) throws IOException {
        List<List<String>> rows = new CsvReader(Objects.requireNonNull(row, "row")).readRows();
        if (rows.size() != 1) {
            throw new IOException("Expected one CSV record.");
        }
        return decode(rows.getFirst(), 1);
    }

    @Override
    public String format(T record) {
        List<String> fields = List.copyOf(codec.encode(Objects.requireNonNull(record, "record")));
        if (fields.size() != header.size()) {
            throw new IllegalArgumentException("Encoded record has the wrong number of CSV columns.");
        }
        return formatFields(fields);
    }

    private T decode(List<String> fields, int row) throws IOException {
        if (fields.size() != header.size()) {
            throw new IOException("Wrong number of columns in CSV record " + row + ".");
        }
        try {
            return Objects.requireNonNull(codec.decode(fields), "decoded record");
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IOException("Invalid data in CSV record " + row + ".", e);
        }
    }

    private void checkUnique(List<T> records) throws IOException {
        for (int i = 0; i < keys.size(); i++) {
            Set<String> seen = new HashSet<>();
            for (T record : records) {
                String value = keys.get(i).apply(record);
                if (value == null || value.isBlank() || !seen.add(value)) {
                    String key = i == 0 ? "record ID" : "unique key " + i;
                    throw new IOException("Blank or duplicate " + key + " in " + file.getFileName() + ".");
                }
            }
        }
    }

    private static synchronized void writeLocked(Path file, Write write) throws IOException {
        Files.createDirectories(file.getParent());
        // Use a separate lock file because saving replaces the CSV itself.
        Path lockFile = file.resolveSibling("." + file.getFileName() + ".lock");
        try (FileChannel channel = FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             FileLock lock = channel.lock()) {
            if (!lock.isValid()) {
                throw new IOException("Could not lock " + file.getFileName() + ".");
            }
            write.run();
        }
    }

    private void replaceFile(List<T> records) throws IOException {
        checkUnique(records);
        Path temporary = Files.createTempFile(file.getParent(), ".csv-", ".tmp");
        try {
            try (var writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                writer.write(formatFields(header));
                writer.write("\r\n");
                for (T record : records) {
                    writer.write(format(record));
                    writer.write("\r\n");
                }
            }
            // Move the complete file into place so readers never see a half-written row.
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static String formatFields(List<String> fields) {
        return String.join(",", fields.stream().map(FileCsvDatabase::escapeField).toList());
    }

    private static String escapeField(String value) {
        if (value.isEmpty() || value.indexOf(',') >= 0 || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private static final class CsvReader {
        private final String content;
        private int next;

        CsvReader(String content) {
            this.content = content;
        }

        List<List<String>> readRows() throws IOException {
            List<List<String>> rows = new ArrayList<>();
            while (!atEnd()) {
                int record = rows.size() + 1;
                List<String> fields = new ArrayList<>();
                fields.add(readField(record));
                while (take(',')) {
                    fields.add(readField(record));
                }
                rows.add(List.copyOf(fields));

                // Quoted line breaks were already read as part of their field.
                take('\r');
                take('\n');
            }
            return rows;
        }

        private String readField(int record) throws IOException {
            if (take('"')) {
                return readQuotedField(record);
            }

            int start = next;
            while (!atEnd() && !atSeparator()) {
                if (content.charAt(next) == '"') {
                    throw malformed(record);
                }
                next++;
            }
            return content.substring(start, next);
        }

        private String readQuotedField(int record) throws IOException {
            StringBuilder field = new StringBuilder();
            while (!atEnd()) {
                char character = content.charAt(next++);
                if (character == '"' && !take('"')) {
                    if (!atEnd() && !atSeparator()) {
                        throw malformed(record);
                    }
                    return field.toString();
                }
                field.append(character);
            }
            throw malformed(record);
        }

        private boolean atEnd() {
            return next == content.length();
        }

        private boolean atSeparator() {
            char nextCharacter = content.charAt(next);
            return nextCharacter == ',' || nextCharacter == '\r' || nextCharacter == '\n';
        }

        private boolean take(char expected) {
            if (atEnd() || content.charAt(next) != expected) {
                return false;
            }
            next++;
            return true;
        }

        private static IOException malformed(int record) {
            return new IOException("Malformed quotes in CSV record " + record + ".");
        }
    }

    @FunctionalInterface
    private interface Write {
        void run() throws IOException;
    }
}
