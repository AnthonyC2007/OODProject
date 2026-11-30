package ie.ul.ood;

import java.io.BufferedReader;
import java.io.Console;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.ServiceLoader;

/** Runs the account session and dispatches commands to the user's menu. */
public final class CLI {
    private static final String QUIT_LOGIN = ":quit";
    private static final List<String> ACCOUNT_HEADER =
            List.of("user_id", "name", "login", "role", "password", "department_code");

    private final BufferedReader input;
    private final PrintWriter output;
    private final CsvDatabase<User> accounts;
    private final Console console;
    private final Menu.Context context = new SessionContext();
    private User currentUser;

    /**
     * Creates a session with the given input and output streams.
     *
     * @param input source of menu and sign-in responses
     * @param output destination for prompts and messages
     * @param accounts store used to read and save accounts
     */
    public CLI(Reader input, PrintWriter output, CsvDatabase<User> accounts) {
        this(input, output, accounts, null);
    }

    private CLI(Reader input, PrintWriter output, CsvDatabase<User> accounts, Console console) {
        this.input = new BufferedReader(Objects.requireNonNull(input, "input"));
        this.output = Objects.requireNonNull(output, "output");
        this.accounts = Objects.requireNonNull(accounts, "accounts");
        this.console = console;
    }

    /** {@return the signed-in user, or an empty value outside a session} */
    public Optional<User> currentUser() {
        return Optional.ofNullable(currentUser);
    }

    /**
     * Runs the sign-in and role menus until the user exits or input ends.
     *
     * @throws IOException if the session cannot load accounts or read input
     */
    public void run() throws IOException {
        context.show("Academic progression system");
        context.show("Enter " + QUIT_LOGIN + " at the login prompt to exit.");
        if (accounts.loadAll().isEmpty()) {
            context.show("No accounts found. Start with --add-department to create a department account.");
            return;
        }

        try {
            while (signIn()) {
                if (!runMenu()) {
                    break;
                }
            }
        } catch (EOFException ignored) {
            // A closed input stream ends the session, even halfway through a form.
        } finally {
            currentUser = null;
            context.show("Goodbye.");
        }
    }

    private boolean signIn() throws IOException {
        while (true) {
            String login = context.ask("Login");
            if (QUIT_LOGIN.equalsIgnoreCase(login)) {
                return false;
            }

            String password = context.askPassword("Password");
            String key = login.toLowerCase(Locale.ROOT);
            User account = accounts.loadAll().stream()
                    .filter(user -> user.login().equals(key))
                    .findFirst()
                    .orElse(null);
            if (account != null && account.checkLogin(password)) {
                currentUser = account;
                context.show("Signed in as " + account.name() + " (" + account.role() + ").");
                return true;
            }
            context.show("Invalid login or password.");
        }
    }

    // Logging out returns to sign-in. Quitting ends the program.
    private boolean runMenu() throws IOException {
        while (true) {
            Menu menu = currentUser.menu();
            menu.showOptions(context);
            String choice = context.ask("Choice");
            if ("q".equalsIgnoreCase(choice)) {
                return false;
            }
            if ("0".equals(choice)) {
                currentUser = null;
                context.show("Logged out.");
                return true;
            }
            dispatch(menu, choice);
        }
    }

    private void dispatch(Menu menu, String input) throws IOException {
        int choice;
        try {
            choice = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            context.show("Choose a number from the menu, or q to exit.");
            return;
        }
        try {
            menu.handleChoice(choice, context);
        } catch (EOFException e) {
            throw e;
        } catch (IllegalArgumentException | IllegalStateException | IOException e) {
            context.show("Action failed. " + e.getMessage());
        }
    }

    /**
     * Configures the CSV account store with unique user IDs and sign-in names.
     *
     * @param file path of the accounts CSV
     * @param services academic operations attached to accounts when loaded, or {@code null} for account-only use
     * @return the configured account store
     */
    public static CsvDatabase<User> openAccounts(Path file, AcademicServices services) {
        return CsvDatabase.open(file, ACCOUNT_HEADER, User::userId, List.of(User::login),
                new CsvDatabase.RowCodec<>() {
                    @Override
                    public User decode(List<String> fields) {
                        User.Role role = User.Role.valueOf(fields.get(3));
                        String department = fields.get(5);
                        if (role == User.Role.STUDENT && !department.isEmpty()) {
                            throw new IllegalArgumentException("Student accounts have no department code.");
                        }
                        return createAccount(role, fields.get(0), fields.get(1), fields.get(2),
                                fields.get(4), department, services);
                    }

                    @Override
                    public List<String> encode(User user) {
                        String department = switch (user) {
                            case Department value -> value.code();
                            case Faculty value -> value.departmentCode();
                            case Student ignored -> "";
                            default -> throw new IllegalArgumentException("Unsupported account type.");
                        };
                        return List.of(user.userId(), user.name(), user.login(), user.role().name(),
                                user.password(), department);
                    }
                });
    }

    // The CSV stores account details. Attach the academic services when building the role.
    private static User createAccount(User.Role role, String id, String name, String login, String password,
                                      String department, AcademicServices services) {
        return switch (role) {
            case STUDENT -> new Student(id, name, login, password, services);
            case FACULTY -> new Faculty(id, name, login, password, department, services);
            case DEPARTMENT -> new Department(id, name, login, password, department, services, services);
        };
    }

    /** The team's course, assessment and progression code implements this adapter. */
    public interface AcademicServices extends Student.Records, Faculty.Records, Department.Operations {
    }

    /**
     * Starts the session or provisions a staff account.
     *
     * @param args accounts CSV path, optionally preceded by {@code --add-department} or {@code --add-faculty}
     */
    public static void main(String[] args) {
        User.Role staffRole = null;
        if (args.length == 2) {
            staffRole = switch (args[0]) {
                case "--add-department" -> User.Role.DEPARTMENT;
                case "--add-faculty" -> User.Role.FACULTY;
                default -> null;
            };
        }
        if (staffRole == null && (args.length != 1 || args[0].startsWith("--"))) {
            System.err.println("Usage: CLI [--add-department | --add-faculty] <accounts.csv>");
            return;
        }

        AcademicServices services = ServiceLoader.load(AcademicServices.class).findFirst().orElse(null);
        Console console = System.console();
        Reader input = console == null ? new InputStreamReader(System.in, StandardCharsets.UTF_8) : console.reader();
        PrintWriter output = console == null ? new PrintWriter(System.out, true, StandardCharsets.UTF_8)
                : console.writer();
        try {
            CsvDatabase<User> accounts = openAccounts(Path.of(args[args.length - 1]), services);
            CLI cli = new CLI(input, output, accounts, console);
            if (staffRole == null) {
                cli.run();
            } else {
                cli.addStaff(staffRole, services);
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("CLI error. " + e.getMessage());
            System.exit(1);
        }
    }

    private void addStaff(User.Role role, AcademicServices services) throws IOException {
        String code = context.ask("Department code");
        String name = context.ask("Name");
        String id = context.ask("User ID");
        String login = context.ask("Login");
        String password = context.askPassword("Initial password");
        accounts.add(createAccount(role, id, name, login, password, code, services));
        context.show(role == User.Role.DEPARTMENT ? "Department account saved." : "Faculty account saved.");
    }

    private final class SessionContext implements Menu.Context {
        @Override
        public String ask(String prompt) throws IOException {
            return read(prompt).strip();
        }

        @Override
        public String askPassword(String prompt) throws IOException {
            if (console == null) {
                return read(prompt);
            }
            char[] password = console.readPassword("%s: ", prompt);
            if (password == null) {
                throw new EOFException("Input ended.");
            }
            return new String(password);
        }

        @Override
        public void show(String text) {
            output.println(text);
            output.flush();
        }

        @Override
        public void addStudent(Student student) throws IOException {
            if (!(currentUser instanceof Department)) {
                throw new IllegalStateException("Only a department can add student accounts.");
            }
            accounts.add(student);
        }

        private String read(String prompt) throws IOException {
            String value;
            if (console == null) {
                output.print(prompt + ": ");
                output.flush();
                value = input.readLine();
            } else {
                value = console.readLine("%s: ", prompt);
            }
            if (value == null) {
                throw new EOFException("Input ended.");
            }
            return value;
        }
    }
}
