package ie.ul.ood;

import java.io.IOException;
import java.util.Locale;
import java.util.Objects;

/** Department accounts administer courses, registration and exam-board runs. */
public final class Department extends User {
    private final String code;
    private final Student.Records studentRecords;
    private final Operations operations;
    private final Menu menu;

    /**
     * Creates a department account.
     *
     * @param userId unique account ID
     * @param name display name
     * @param login sign-in name
     * @param password demo password of at least eight characters
     * @param code department code
     * @param studentRecords records service for new student accounts, or {@code null} for account-only use
     * @param operations department service, or {@code null} for account-only use
     */
    public Department(String userId, String name, String login, String password, String code,
                      Student.Records studentRecords, Operations operations) {
        super(userId, name, login, password);
        this.code = required(code, "Department code");
        this.studentRecords = studentRecords;
        this.operations = operations;
        menu = Menu.of(
                new Menu.Option("Add a student account", this::promptForStudent),
                new Menu.Option("Add a course", this::promptForCourse),
                new Menu.Option("Add a module to a course", this::promptForModule),
                new Menu.Option("Register a student for a study period", this::promptForRegistration),
                new Menu.Option("Run an exam board", context ->
                        context.show(holdExamBoard(context.ask("Course code"), context.ask("Academic year"),
                                context.askPositiveInt("Semester"))))
        );
    }

    @Override
    public Role role() {
        return Role.DEPARTMENT;
    }

    @Override
    public Menu menu() {
        return menu;
    }

    /** {@return the code of the department this account manages} */
    public String code() {
        return code;
    }

    /**
     * Builds a student account that can be saved before course enrolment.
     *
     * @param userId unique student ID
     * @param name student display name
     * @param login sign-in name
     * @param password initial password of at least eight characters
     * @return the new account, ready to be saved
     * @throws IllegalArgumentException if account details are invalid
     */
    public Student createStudentAccount(String userId, String name, String login, String password) {
        return new Student(userId, name, login, password, studentRecords);
    }

    /**
     * Adds a course to this department.
     *
     * @param courseCode code of the new course
     * @param name course name
     * @param level undergraduate or postgraduate
     * @param durationYears course length in years
     * @throws IOException if the course cannot be saved
     * @throws IllegalArgumentException if a required text field is blank or the duration is below one year
     * @throws IllegalStateException if academic services are disconnected
     */
    public void addCourse(String courseCode, String name, CourseLevel level, int durationYears) throws IOException {
        requireAcademicData(operations).addCourse(code, required(courseCode, "Course code"), required(name, "Name"),
                Objects.requireNonNull(level, "level"), positive(durationYears, "Duration"));
    }

    /**
     * Adds a module to a course in this department.
     *
     * @param courseCode course that will include the module
     * @param moduleCode code of the new module
     * @param name module name
     * @param credits number of credits the module carries
     * @param yearOfStudy year when the module is taught
     * @param semester semester when the module is taught
     * @param facultyId ID of the assigned faculty member
     * @throws IOException if the module cannot be saved
     * @throws IllegalArgumentException if a required text field is blank or a number is below one
     * @throws IllegalStateException if academic services are disconnected
     */
    public void addModule(String courseCode, String moduleCode, String name, int credits,
                          int yearOfStudy, int semester, String facultyId) throws IOException {
        requireAcademicData(operations).addModule(code, required(courseCode, "Course code"),
                required(moduleCode, "Module code"), required(name, "Name"), positive(credits, "Credits"),
                positive(yearOfStudy, "Year of study"), positive(semester, "Semester"),
                required(facultyId, "Faculty ID"));
    }

    /**
     * Registers a student for a study period in this department.
     *
     * @param studentId ID of the student being registered
     * @param courseCode course the student is joining
     * @param academicYear academic year of registration
     * @param yearOfStudy year the student is entering
     * @param semester semester of registration
     * @throws IOException if registration cannot be saved
     * @throws IllegalArgumentException if a required text field is blank or a number is below one
     * @throws IllegalStateException if academic services are disconnected
     */
    public void registerStudent(String studentId, String courseCode, String academicYear,
                                int yearOfStudy, int semester) throws IOException {
        requireAcademicData(operations).registerStudent(code, required(studentId, "Student ID"),
                required(courseCode, "Course code"), required(academicYear, "Academic year"),
                positive(yearOfStudy, "Year of study"), positive(semester, "Semester"));
    }

    /**
     * Runs an exam board for a course in this department.
     *
     * @param courseCode course whose results are being reviewed
     * @param academicYear academic year being reviewed
     * @param semester semester being reviewed
     * @return the formatted exam-board summary
     * @throws IOException if the results cannot be read or the outcome cannot be saved
     * @throws IllegalArgumentException if a required text field is blank or the semester is below one
     * @throws IllegalStateException if academic services are disconnected
     */
    public String holdExamBoard(String courseCode, String academicYear, int semester) throws IOException {
        return requireAcademicData(operations).holdExamBoard(code, required(courseCode, "Course code"),
                required(academicYear, "Academic year"), positive(semester, "Semester"));
    }

    private void promptForStudent(Menu.Context context) throws IOException {
        String id = context.ask("Student ID");
        String name = context.ask("Student name");
        String login = context.ask("Student login");
        String password = context.askPassword("Initial password");
        context.addStudent(createStudentAccount(id, name, login, password));
        context.show("Student account saved.");
    }

    private void promptForCourse(Menu.Context context) throws IOException {
        addCourse(context.ask("Course code"), context.ask("Course name"),
                CourseLevel.fromInput(context.ask("Level (UG/PG)")), context.askPositiveInt("Duration in years"));
        context.show("Course added.");
    }

    private void promptForModule(Menu.Context context) throws IOException {
        addModule(context.ask("Course code"), context.ask("Module code"), context.ask("Module name"),
                context.askPositiveInt("Credits"), context.askPositiveInt("Year of study"),
                context.askPositiveInt("Semester"), context.ask("Faculty ID"));
        context.show("Module added.");
    }

    private void promptForRegistration(Menu.Context context) throws IOException {
        registerStudent(context.ask("Student ID"), context.ask("Course code"), context.ask("Academic year"),
                context.askPositiveInt("Year of study"), context.askPositiveInt("Semester"));
        context.show("Student registered.");
    }

    /** Identifies the level of a course. */
    public enum CourseLevel {
        /** Undergraduate course. */
        UNDERGRADUATE,
        /** Postgraduate course. */
        POSTGRADUATE;

        static CourseLevel fromInput(String value) {
            return switch (value.toUpperCase(Locale.ROOT)) {
                case "UG", "UNDERGRADUATE" -> UNDERGRADUATE;
                case "PG", "POSTGRADUATE" -> POSTGRADUATE;
                default -> throw new IllegalArgumentException("Enter UG or PG for the course level.");
            };
        }
    }

    /**
     * Provides academic operations scoped to the supplied department.
     * Implementations check course ownership and apply registration and progression rules.
     */
    public interface Operations {
        /**
         * Adds a course under the given department.
         *
         * @param departmentCode department that owns the course
         * @param courseCode code of the new course
         * @param name course name
         * @param level undergraduate or postgraduate
         * @param durationYears course length in years
         * @throws IOException if the course cannot be saved
         */
        void addCourse(String departmentCode, String courseCode, String name,
                       CourseLevel level, int durationYears) throws IOException;
        /**
         * Adds a module to a course under the given department.
         *
         * @param departmentCode department that owns the course
         * @param courseCode course that will include the module
         * @param moduleCode code of the new module
         * @param name module name
         * @param credits number of credits the module carries
         * @param yearOfStudy year when the module is taught
         * @param semester semester when the module is taught
         * @param facultyId ID of the assigned faculty member
         * @throws IOException if the module cannot be saved
         */
        void addModule(String departmentCode, String courseCode, String moduleCode, String name, int credits,
                       int yearOfStudy, int semester, String facultyId) throws IOException;
        /**
         * Registers a student for a study period.
         *
         * @param departmentCode department that owns the course
         * @param studentId ID of the student being registered
         * @param courseCode course the student is joining
         * @param academicYear academic year of registration
         * @param yearOfStudy year the student is entering
         * @param semester semester of registration
         * @throws IOException if registration cannot be saved
         */
        void registerStudent(String departmentCode, String studentId, String courseCode, String academicYear,
                             int yearOfStudy, int semester) throws IOException;
        /**
         * Applies the exam-board rules for a course and study period.
         *
         * @param departmentCode department that owns the course
         * @param courseCode course whose results are being reviewed
         * @param academicYear academic year being reviewed
         * @param semester semester being reviewed
         * @return the formatted exam-board summary
         * @throws IOException if the results cannot be read or the outcome cannot be saved
         */
        String holdExamBoard(String departmentCode, String courseCode, String academicYear,
                             int semester) throws IOException;
    }
}
