package ie.ul.ood;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.Function;

final class AcademicAdapter implements CLI.AcademicServices {
    private static final double MINIMUM_QCA = 2.00;

    private final QcaCalculator calculator = new QcaCalculator();
    private final CsvDatabase<User> accounts;
    private final CsvDatabase<CourseRow> courses;
    private final CsvDatabase<ModuleRow> modules;
    private final CsvDatabase<EnrollmentRow> enrollments;
    private final CsvDatabase<ResultRow> results;

    AcademicAdapter(Path accountsFile) {
        Path folder = accountsFile.toAbsolutePath().getParent();
        accounts = CLI.openAccounts(accountsFile, this);
        courses = CsvDatabase.open(folder.resolve("courses.csv"),
                List.of("course_code", "name", "level", "duration_years", "department_code"),
                CourseRow::code, codec(
                        f -> new CourseRow(f.get(0), f.get(1), Department.CourseLevel.valueOf(f.get(2)),
                                Integer.parseInt(f.get(3)), f.get(4)),
                        r -> List.of(r.code(), r.name(), r.level().name(), String.valueOf(r.durationYears()),
                                r.departmentCode())));
        modules = CsvDatabase.open(folder.resolve("modules.csv"),
                List.of("course_code", "module_code", "name", "credits", "year_of_study", "semester", "faculty_id"),
                ModuleRow::id, codec(
                        f -> new ModuleRow(f.get(0), f.get(1), f.get(2), Integer.parseInt(f.get(3)),
                                Integer.parseInt(f.get(4)), Integer.parseInt(f.get(5)), f.get(6)),
                        r -> List.of(r.courseCode(), r.moduleCode(), r.name(), String.valueOf(r.credits()),
                                String.valueOf(r.yearOfStudy()), String.valueOf(r.semester()), r.facultyId())));
        enrollments = CsvDatabase.open(folder.resolve("enrollments.csv"),
                List.of("student_id", "course_code", "academic_year", "year_of_study", "semester", "repeat",
                        "decision", "reason"),
                EnrollmentRow::id, codec(
                        f -> new EnrollmentRow(f.get(0), f.get(1), f.get(2), Integer.parseInt(f.get(3)),
                                Integer.parseInt(f.get(4)), Boolean.parseBoolean(f.get(5)), f.get(6), f.get(7)),
                        r -> List.of(r.studentId(), r.courseCode(), r.academicYear(), String.valueOf(r.yearOfStudy()),
                                String.valueOf(r.semester()), String.valueOf(r.repeat()), r.decision(), r.reason())));
        results = CsvDatabase.open(folder.resolve("results.csv"),
                List.of("student_id", "academic_year", "semester", "module_code", "grade", "attempt", "faculty_id"),
                ResultRow::id, codec(
                        f -> new ResultRow(f.get(0), f.get(1), Integer.parseInt(f.get(2)), f.get(3), f.get(4),
                                Integer.parseInt(f.get(5)), f.get(6)),
                        r -> List.of(r.studentId(), r.academicYear(), String.valueOf(r.semester()), r.moduleCode(),
                                r.grade(), String.valueOf(r.attempt()), r.facultyId())));
    }

    @Override
    public String studentTranscript(String studentId) throws IOException {
        Snapshot data = load();
        return transcript(data, student(data.users(), studentId)).formatForCli().stripTrailing();
    }

    @Override
    public OptionalDouble currentQca(String studentId) throws IOException {
        Snapshot data = load();
        Transcript transcript = transcript(data, student(data.users(), studentId));
        List<Enrollment> periods = transcript.enrollmentsByPeriod();
        return periods.isEmpty() ? OptionalDouble.empty() : transcript.semesterQca(periods.getLast());
    }

    @Override
    public OptionalDouble overallQca(String studentId) throws IOException {
        Snapshot data = load();
        return transcript(data, student(data.users(), studentId)).overallQca();
    }

    @Override
    public List<String> assignedModuleCodes(String facultyId) throws IOException {
        return modules.loadAll().stream()
                .filter(row -> row.facultyId().equals(facultyId))
                .map(ModuleRow::moduleCode)
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    public void submitResult(String facultyId, String studentId, String academicYear, int semester,
                             String moduleCode, String gradeCode) throws IOException {
        Snapshot data = load();
        Faculty faculty = faculty(data.users(), facultyId);
        Enrollment enrollment = data.enrollments().get(key(studentId, academicYear, semester));
        if (enrollment == null) {
            throw new IllegalArgumentException(studentId + " is not registered for " + academicYear
                    + " semester " + semester + ".");
        }
        Module module = moduleIn(enrollment, moduleCode);
        if (!module.getTeacher().userId().equals(faculty.userId())) {
            throw new IllegalArgumentException("You are not assigned to " + module.getCode() + " on "
                    + enrollment.getCourse().getCode() + ".");
        }
        int attempt = 1 + (int) data.enrollments().values().stream()
                .filter(other -> other != enrollment && other.getStudent() == enrollment.getStudent())
                .flatMap(other -> other.results().stream())
                .filter(result -> result.getModule().getCode().equals(module.getCode()))
                .count();
        ModuleResult result = new ModuleResult(module, Grade.fromText(gradeCode), attempt, faculty);
        enrollment.addResult(result);
        results.add(new ResultRow(enrollment.getStudent().userId(), enrollment.getAcademicYear(),
                enrollment.getSemester(), module.getCode(), result.getGrade().name(), attempt, faculty.userId()));
    }

    @Override
    public String facultyTranscript(String facultyId, String studentId) throws IOException {
        Snapshot data = load();
        Faculty faculty = faculty(data.users(), facultyId);
        Student student = student(data.users(), studentId);
        boolean teachesStudent = data.enrollments().values().stream()
                .filter(enrollment -> enrollment.getStudent() == student)
                .flatMap(enrollment -> enrollment.getCourse()
                        .modulesFor(enrollment.getYearOfStudy(), enrollment.getSemester()).stream())
                .anyMatch(module -> module.getTeacher().userId().equals(faculty.userId()));
        if (!teachesStudent) {
            throw new IllegalArgumentException("You can view transcripts only for students on your modules.");
        }
        return transcript(data, student).formatForCli().stripTrailing();
    }

    @Override
    public void addCourse(String departmentCode, String courseCode, String name,
                          Department.CourseLevel level, int durationYears) throws IOException {
        Snapshot data = load();
        CourseRow row = new CourseRow(courseCode.strip().toUpperCase(Locale.ROOT), name.strip(), level,
                durationYears, departmentCode.strip());
        if (data.courses().containsKey(row.code())) {
            throw new IllegalArgumentException("Course " + row.code() + " already exists.");
        }
        course(row, data.users());
        courses.add(row);
    }

    @Override
    public void addModule(String departmentCode, String courseCode, String moduleCode, String name, int credits,
                          int yearOfStudy, int semester, String facultyId) throws IOException {
        Snapshot data = load();
        Course course = ownedCourse(data, departmentCode, courseCode);
        Faculty faculty = faculty(data.users(), facultyId);
        Module module = new Module(moduleCode, name, credits, semester, faculty);
        if (modules.findById(course.getCode() + "|" + module.getCode()).isPresent()) {
            throw new IllegalArgumentException(module.getCode() + " is already part of " + course.getCode() + ".");
        }
        course.addModule(yearOfStudy, module);
        modules.add(new ModuleRow(course.getCode(), module.getCode(), module.getName(), credits, yearOfStudy,
                semester, faculty.userId()));
    }

    @Override
    public void registerStudent(String departmentCode, String studentId, String courseCode, String academicYear,
                                int yearOfStudy, int semester) throws IOException {
        Snapshot data = load();
        Course course = ownedCourse(data, departmentCode, courseCode);
        Student student = student(data.users(), studentId);
        if (data.enrollments().containsKey(key(student.userId(), academicYear, semester))) {
            throw new IllegalArgumentException(student.userId() + " is already registered for " + academicYear
                    + " semester " + semester + ".");
        }
        boolean repeat = course.enrollments().stream().anyMatch(earlier -> earlier.getStudent() == student
                && earlier.getYearOfStudy() == yearOfStudy && earlier.getSemester() == semester);
        Enrollment enrollment = new Enrollment(student, course, academicYear, yearOfStudy, semester, repeat);
        enrollments.add(new EnrollmentRow(student.userId(), course.getCode(), enrollment.getAcademicYear(),
                yearOfStudy, semester, repeat, "", ""));
    }

    @Override
    public String holdExamBoard(String departmentCode, String courseCode, String academicYear,
                                int semester) throws IOException {
        Snapshot data = load();
        Course course = ownedCourse(data, departmentCode, courseCode);
        ExamBoard board = new ExamBoard(course, academicYear.strip(), semester, calculator);
        List<Enrollment> period = board.gatherEnrollments();
        if (period.isEmpty()) {
            return "No students are registered on " + course.getCode() + " for " + academicYear.strip()
                    + " semester " + semester + ".";
        }
        board.evaluateStudents();
        List<EnrollmentRow> updated = new ArrayList<>();
        for (EnrollmentRow row : enrollments.loadAll()) {
            Enrollment enrollment = data.enrollments().get(row.id());
            updated.add(period.contains(enrollment) ? row.decide(enrollment.getDecision().orElseThrow()) : row);
        }
        enrollments.saveAll(updated);
        return board.generateReport().stripTrailing();
    }

    private Snapshot load() throws IOException {
        Map<String, User> users = new HashMap<>();
        for (User user : accounts.loadAll()) {
            users.put(user.userId(), user);
        }
        Map<String, Course> courseMap = new LinkedHashMap<>();
        for (CourseRow row : courses.loadAll()) {
            courseMap.put(row.code(), course(row, users));
        }
        for (ModuleRow row : modules.loadAll()) {
            stored(courseMap, row.courseCode()).addModule(row.yearOfStudy(), new Module(row.moduleCode(),
                    row.name(), row.credits(), row.semester(), faculty(users, row.facultyId())));
        }
        List<EnrollmentRow> enrollmentRows = enrollments.loadAll();
        Map<String, Enrollment> enrollmentMap = new LinkedHashMap<>();
        for (EnrollmentRow row : enrollmentRows) {
            Course course = stored(courseMap, row.courseCode());
            Enrollment enrollment = new Enrollment(student(users, row.studentId()), course, row.academicYear(),
                    row.yearOfStudy(), row.semester(), row.repeat());
            course.addEnrollment(enrollment);
            enrollmentMap.put(row.id(), enrollment);
        }
        for (ResultRow row : results.loadAll()) {
            Enrollment enrollment = enrollmentMap.get(key(row.studentId(), row.academicYear(), row.semester()));
            if (enrollment == null) {
                throw new IOException("results.csv has a result for an unknown registration.");
            }
            enrollment.addResult(new ModuleResult(moduleIn(enrollment, row.moduleCode()),
                    Grade.fromText(row.grade()), row.attempt(), faculty(users, row.facultyId())));
        }
        for (EnrollmentRow row : enrollmentRows) {
            Enrollment enrollment = enrollmentMap.get(row.id());
            if (!row.decision().isEmpty() && enrollment.hasCompleteResults()) {
                enrollment.recordDecision(new ProgressionDecision(ProgressionStatus.valueOf(row.decision()),
                        row.reason()));
            }
        }
        return new Snapshot(users, courseMap, enrollmentMap);
    }

    private Transcript transcript(Snapshot data, Student student) {
        List<Enrollment> own = data.enrollments().values().stream()
                .filter(enrollment -> enrollment.getStudent() == student)
                .toList();
        return new Transcript(student, own, LocalDate.now(), calculator);
    }

    private static Course course(CourseRow row, Map<String, User> users) {
        Department department = users.values().stream()
                .filter(user -> user instanceof Department owner && owner.code().equalsIgnoreCase(row.departmentCode()))
                .map(Department.class::cast)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No department account has code "
                        + row.departmentCode() + "."));
        if (row.level() == Department.CourseLevel.POSTGRADUATE) {
            return new PostgraduateCourse(row.code(), row.name(), row.durationYears(), department, MINIMUM_QCA);
        }
        return new UndergraduateCourse(row.code(), row.name(), row.durationYears(), department, MINIMUM_QCA);
    }

    private static Course ownedCourse(Snapshot data, String departmentCode, String courseCode) {
        Course course = data.courses().get(courseCode.strip().toUpperCase(Locale.ROOT));
        if (course == null || !course.getDepartment().code().equalsIgnoreCase(departmentCode.strip())) {
            throw new IllegalArgumentException("Your department has no course " + courseCode.strip() + ".");
        }
        return course;
    }

    private static Course stored(Map<String, Course> courseMap, String courseCode) throws IOException {
        Course course = courseMap.get(courseCode);
        if (course == null) {
            throw new IOException("Data refers to unknown course " + courseCode + ".");
        }
        return course;
    }

    private static Module moduleIn(Enrollment enrollment, String moduleCode) {
        return enrollment.getCourse().modulesFor(enrollment.getYearOfStudy(), enrollment.getSemester()).stream()
                .filter(module -> module.getCode().equalsIgnoreCase(moduleCode.strip()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(moduleCode.strip() + " is not part of "
                        + enrollment + "."));
    }

    private static Student student(Map<String, User> users, String studentId) {
        if (users.get(studentId.strip()) instanceof Student student) {
            return student;
        }
        throw new IllegalArgumentException("No student account has ID " + studentId.strip() + ".");
    }

    private static Faculty faculty(Map<String, User> users, String facultyId) {
        if (users.get(facultyId.strip()) instanceof Faculty faculty) {
            return faculty;
        }
        throw new IllegalArgumentException("No faculty account has ID " + facultyId.strip() + ".");
    }

    private static String key(String studentId, String academicYear, int semester) {
        return studentId.strip() + "|" + academicYear.strip() + "|" + semester;
    }

    private static <T> CsvDatabase.RowCodec<T> codec(Function<List<String>, T> reader,
                                                     Function<T, List<String>> writer) {
        return new CsvDatabase.RowCodec<>() {
            @Override
            public T decode(List<String> fields) {
                return reader.apply(fields);
            }

            @Override
            public List<String> encode(T record) {
                return writer.apply(record);
            }
        };
    }

    private record Snapshot(Map<String, User> users, Map<String, Course> courses,
                            Map<String, Enrollment> enrollments) {
    }

    private record CourseRow(String code, String name, Department.CourseLevel level, int durationYears,
                             String departmentCode) {
    }

    private record ModuleRow(String courseCode, String moduleCode, String name, int credits, int yearOfStudy,
                             int semester, String facultyId) {
        String id() {
            return courseCode + "|" + moduleCode;
        }
    }

    private record EnrollmentRow(String studentId, String courseCode, String academicYear, int yearOfStudy,
                                 int semester, boolean repeat, String decision, String reason) {
        String id() {
            return key(studentId, academicYear, semester);
        }

        EnrollmentRow decide(ProgressionDecision outcome) {
            return new EnrollmentRow(studentId, courseCode, academicYear, yearOfStudy, semester, repeat,
                    outcome.getStatus().name(), outcome.getReason());
        }
    }

    private record ResultRow(String studentId, String academicYear, int semester, String moduleCode, String grade,
                             int attempt, String facultyId) {
        String id() {
            return key(studentId, academicYear, semester) + "|" + moduleCode;
        }
    }
}
