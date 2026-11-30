package ie.ul.ood;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

/** Faculty can submit results for assigned modules and request transcripts. */
public final class Faculty extends User {
    private final String departmentCode;
    private final Records records;
    private final Menu menu;

    /**
     * Creates a faculty account.
     *
     * @param userId unique faculty ID
     * @param name display name
     * @param login sign-in name
     * @param password demo password of at least eight characters
     * @param departmentCode faculty member's department
     * @param records academic records service, or {@code null} for account-only use
     */
    public Faculty(String userId, String name, String login, String password,
                   String departmentCode, Records records) {
        super(userId, name, login, password);
        this.departmentCode = required(departmentCode, "Department code");
        this.records = records;
        menu = Menu.of(
                new Menu.Option("List my assigned modules", context -> {
                    List<String> modules = assignedModules();
                    context.show(modules.isEmpty() ? "No modules assigned." : String.join(", ", modules));
                }),
                new Menu.Option("Submit a module result", this::promptForResult),
                new Menu.Option("View a student transcript", context ->
                        context.show(viewTranscript(context.ask("Student ID"))))
        );
    }

    @Override
    public Role role() {
        return Role.FACULTY;
    }

    @Override
    public Menu menu() {
        return menu;
    }

    /** {@return the faculty member's department code} */
    public String departmentCode() {
        return departmentCode;
    }

    /**
     * Lists the modules this faculty member can submit results for.
     *
     * @return an unmodifiable list of assigned module codes
     * @throws IOException if assignments cannot be read
     * @throws IllegalStateException if academic services are disconnected
     */
    public List<String> assignedModules() throws IOException {
        return List.copyOf(requireAcademicData(records).assignedModuleCodes(userId()));
    }

    /**
     * Submits a grade for one of this faculty member's assigned modules.
     *
     * @param studentId ID of the student receiving the grade
     * @param academicYear academic year of the result
     * @param semester positive semester number
     * @param moduleCode assigned module code. Matching ignores case.
     * @param gradeCode grade code, passed to the service in uppercase
     * @throws IllegalArgumentException if the input is invalid or the module is unassigned
     * @throws IOException if assignments cannot be read or the result cannot be saved
     * @throws IllegalStateException if academic services are disconnected
     */
    public void submitResult(String studentId, String academicYear, int semester,
                             String moduleCode, String gradeCode) throws IOException {
        String student = required(studentId, "Student ID");
        String year = required(academicYear, "Academic year");
        positive(semester, "Semester");
        String requestedModule = required(moduleCode, "Module code");
        String grade = required(gradeCode, "Grade").toUpperCase(Locale.ROOT);
        // Look up the assigned code so the service receives its original spelling.
        String assignedModule = assignedModules().stream().filter(requestedModule::equalsIgnoreCase)
                .findFirst().orElseThrow(() ->
                        new IllegalArgumentException("You can submit results only for your assigned modules."));
        records.submitResult(userId(), student, year, semester, assignedModule, grade);
    }

    /**
     * Requests a student transcript using this faculty member's access.
     *
     * @param studentId ID of the student whose records to read
     * @return the formatted transcript
     * @throws IOException if records cannot be read
     * @throws IllegalStateException if academic services are disconnected
     */
    public String viewTranscript(String studentId) throws IOException {
        return requireAcademicData(records).facultyTranscript(userId(), required(studentId, "Student ID"));
    }

    private void promptForResult(Menu.Context context) throws IOException {
        submitResult(context.ask("Student ID"), context.ask("Academic year"),
                context.askPositiveInt("Semester"), context.ask("Module code"), context.ask("Grade code"));
        context.show("Result submitted.");
    }

    /** Provides faculty assignments, result entry and authorised transcript views. */
    public interface Records {
        /**
         * Lists the module codes assigned to a faculty member.
         *
         * @param facultyId ID of the faculty member
         * @return the assigned module codes
         * @throws IOException if assignments cannot be read
         */
        List<String> assignedModuleCodes(String facultyId) throws IOException;
        /**
         * Saves a result after checking the faculty member's permission to submit it.
         *
         * @param facultyId ID of the faculty member submitting the result
         * @param studentId ID of the student receiving the grade
         * @param academicYear academic year of the result
         * @param semester semester number
         * @param moduleCode assigned module code
         * @param gradeCode grade code to save
         * @throws IOException if the result cannot be saved
         */
        void submitResult(String facultyId, String studentId, String academicYear, int semester,
                          String moduleCode, String gradeCode) throws IOException;
        /**
         * Formats a transcript after checking the faculty member's access.
         *
         * @param facultyId ID of the faculty member requesting the transcript
         * @param studentId ID of the student whose records to read
         * @return the formatted transcript
         * @throws IOException if records cannot be read
         */
        String facultyTranscript(String facultyId, String studentId) throws IOException;
    }
}
