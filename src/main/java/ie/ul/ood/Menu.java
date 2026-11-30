package ie.ul.ood;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

/** A role supplies its numbered actions. The CLI manages login, logout and exit. */
public abstract class Menu {
    /** Creates a menu whose role actions are supplied by a subclass. */
    public Menu() {
    }

    /** {@return the role actions in display order} */
    protected abstract List<Option> options();

    /**
     * Shows the numbered role actions and the session controls.
     *
     * @param context where to display the menu
     */
    public final void showOptions(Context context) {
        List<Option> entries = options();
        for (int i = 0; i < entries.size(); i++) {
            context.show((i + 1) + ". " + entries.get(i).label());
        }
        context.show("0. Log out");
        context.show("q. Exit");
    }

    /**
     * Runs a numbered role action.
     *
     * @param choice one-based menu number
     * @param context input, output and account access for the action
     * @throws IllegalArgumentException if the number is outside the role menu
     * @throws IOException if the action cannot read or write its data
     */
    public final void handleChoice(int choice, Context context) throws IOException {
        List<Option> entries = options();
        if (choice < 1 || choice > entries.size()) {
            throw new IllegalArgumentException("Choose a number from the menu.");
        }
        entries.get(choice - 1).action().run(context);
    }

    static Menu of(Option... entries) {
        List<Option> options = List.of(entries);
        return new Menu() {
            @Override
            protected List<Option> options() {
                return options;
            }
        };
    }

    /**
     * Pairs a menu label with the action it runs.
     *
     * @param label text shown in the menu
     * @param action command to run when selected
     */
    public record Option(String label, Action action) {
        /**
         * Creates a menu option.
         *
         * @param label text shown in the menu
         * @param action command to run when selected
         * @throws NullPointerException if either argument is null
         */
        public Option {
            Objects.requireNonNull(label, "label");
            Objects.requireNonNull(action, "action");
        }
    }

    /** A command selected from a role menu. */
    @FunctionalInterface
    public interface Action {
        /**
         * Runs this command.
         *
         * @param context input, output and account access for the command
         * @throws IOException if the command cannot read or write its data
         */
        void run(Context context) throws IOException;
    }

    /** Provides the input, output and account operations used by menu actions. */
    public interface Context {
        /**
         * Prompts for a line of text.
         *
         * @param prompt label to display
         * @return the entered text
         * @throws IOException if input fails or ends
         */
        String ask(String prompt) throws IOException;
        /**
         * Prompts for a password.
         *
         * @param prompt label to display
         * @return the entered password
         * @throws IOException if input fails or ends
         */
        String askPassword(String prompt) throws IOException;
        /**
         * Displays a line of text.
         *
         * @param text text to display
         */
        void show(String text);
        /**
         * Saves a new student account.
         *
         * @param student account to save
         * @throws IOException if the account cannot be saved
         */
        void addStudent(Student student) throws IOException;

        /**
         * Prompts for a whole number greater than zero.
         *
         * @param prompt label to display
         * @return the entered number
         * @throws IllegalArgumentException if the input is outside the positive integer range or is invalid
         * @throws IOException if input fails or ends
         */
        default int askPositiveInt(String prompt) throws IOException {
            try {
                return User.positive(Integer.parseInt(ask(prompt)), prompt);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(prompt + " must be a positive whole number.", e);
            }
        }
    }
}
