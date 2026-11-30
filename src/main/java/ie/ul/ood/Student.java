package ie.ul.ood;

import java.io.IOException;
import java.util.Locale;
import java.util.OptionalDouble;

/** Student actions are always scoped to the signed-in student's ID. */
public final class Student extends User {
    private final Records records;
    private final Menu menu;

    /**
     * Creates a student account.
     *
     * @param userId unique student ID
     * @param name display name
     * @param login sign-in name
     * @param password demo password of at least eight characters
     * @param records academic records service, or {@code null} for account-only use
     */
    public Student(String userId, String name, String login, String password, Records records) {
        super(userId, name, login, password);
        this.records = records;
        menu = Menu.of(
                new Menu.Option("View my transcript", context -> context.show(viewTranscript())),
                new Menu.Option("View current semester QCA", context -> context.show(displayQca(currentQca()))),
                new Menu.Option("View cumulative QCA", context -> context.show(displayQca(overallQca())))
        );
    }

    @Override
    public Role role() {
        return Role.STUDENT;
    }

    @Override
    public Menu menu() {
        return menu;
    }

    /**
     * Gets this student's transcript.
     *
     * @return the formatted transcript
     * @throws IOException if records cannot be read
     * @throws IllegalStateException if academic services are disconnected
     */
    public String viewTranscript() throws IOException {
        return requireAcademicData(records).studentTranscript(userId());
    }

    /**
     * Gets this student's current-semester quality credit average (QCA).
     *
     * @return the current QCA, or an empty value if unavailable
     * @throws IOException if records cannot be read
     * @throws IllegalStateException if academic services are disconnected
     */
    public OptionalDouble currentQca() throws IOException {
        return requireAcademicData(records).currentQca(userId());
    }

    /**
     * Gets this student's cumulative QCA.
     *
     * @return the cumulative QCA, or an empty value if unavailable
     * @throws IOException if records cannot be read
     * @throws IllegalStateException if academic services are disconnected
     */
    public OptionalDouble overallQca() throws IOException {
        return requireAcademicData(records).overallQca(userId());
    }

    private static String displayQca(OptionalDouble qca) {
        return qca.isPresent() ? String.format(Locale.ROOT, "QCA %.2f", qca.getAsDouble())
                : "QCA is unavailable for these results.";
    }

    /** Adapter to the team's transcript and QCA implementations. */
    public interface Records {
        /**
         * Formats a transcript for a student.
         *
         * @param studentId ID of the student whose records to read
         * @return the formatted transcript
         * @throws IOException if records cannot be read
         */
        String studentTranscript(String studentId) throws IOException;
        /**
         * Gets a student's current-semester QCA.
         *
         * @param studentId ID of the student whose records to read
         * @return the current QCA, or an empty value if unavailable
         * @throws IOException if records cannot be read
         */
        OptionalDouble currentQca(String studentId) throws IOException;
        /**
         * Gets a student's cumulative QCA.
         *
         * @param studentId ID of the student whose records to read
         * @return the cumulative QCA, or an empty value if unavailable
         * @throws IOException if records cannot be read
         */
        OptionalDouble overallQca(String studentId) throws IOException;
    }
}
