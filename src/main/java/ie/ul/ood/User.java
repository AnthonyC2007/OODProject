package ie.ul.ood;

import java.util.Locale;

/** Common identity and password verification for all three roles. */
public abstract class User {
    private final String userId;
    private final String name;
    private final String login;
    private final String password;

    /**
     * Creates a user from stored account details.
     *
     * @param userId unique account ID
     * @param name display name
     * @param login sign-in name, stored in lowercase
     * @param password demo password of at least eight characters
     * @throws IllegalArgumentException if the account details are invalid
     */
    protected User(String userId, String name, String login, String password) {
        this.userId = required(userId, "User ID");
        this.name = required(name, "Name");
        this.login = normalizeLogin(login);
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Use a password with at least eight characters.");
        }
        this.password = password;
    }

    /** {@return the unique account ID} */
    public final String userId() {
        return userId;
    }

    /** {@return the display name} */
    public final String name() {
        return name;
    }

    /** {@return the lowercase sign-in name} */
    public final String login() {
        return login;
    }

    final String password() {
        return password;
    }

    /** {@return the account's role} */
    public abstract Role role();

    /** {@return the menu for this account's role} */
    public abstract Menu menu();

    /**
     * Checks the entered password against the account password.
     *
     * @param enteredPassword password to check
     * @return whether the passwords match exactly
     */
    public final boolean checkLogin(String enteredPassword) {
        return password.equals(enteredPassword);
    }

    static String normalizeLogin(String login) {
        String normalized = required(login, "Login").toLowerCase(Locale.ROOT);
        if (normalized.equals(":quit") || normalized.codePoints().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("Choose a login without spaces or reserved commands.");
        }
        return normalized;
    }

    static String required(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value.strip();
    }

    static <T> T requireAcademicData(T services) {
        if (services == null) {
            throw new IllegalStateException("Academic services are not connected.");
        }
        return services;
    }

    static int positive(int value, String label) {
        if (value < 1) {
            throw new IllegalArgumentException(label + " must be a positive whole number.");
        }
        return value;
    }

    /** Identifies the three account roles. */
    public enum Role {
        /** Student account for viewing personal academic records. */
        STUDENT,
        /** Faculty account for teaching and assessment tasks. */
        FACULTY,
        /** Department account for course and registration administration. */
        DEPARTMENT
    }
}
