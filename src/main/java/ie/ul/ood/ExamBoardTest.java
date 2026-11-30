package ie.ul.ood;

public class ExamBoardTest {

    public static void main(String[] args){
        Faculty teacher = new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null);
        Department dept = new Department("D001", "Computer Science", "csdept", "password123", "CS", null, null);
        Course lm121 = new UndergraduateCourse("LM121", "Computer Science", 4, dept, 2.00);
        QcaCalculator calc = new QcaCalculator();

        Module cs1 = new Module("CS1001", "Programming", 6, 1, teacher);
        Module cs2 = new Module("CS1002", "Maths", 6, 1, teacher);
        lm121.addModule(1, cs1);
        lm121.addModule(1, cs2);

        Student s1 = new Student("S001", "Good Student", "good", "password123", null);
        Student s2 = new Student("S002", "Weak Student", "weak", "password123", null);
        Enrollment good = new Enrollment(s1, lm121, "26/27", 1, 1, false);
        Enrollment weak = new Enrollment(s2, lm121, "26/27", 1, 1, false);
        lm121.addEnrollment(good);
        lm121.addEnrollment(weak);

        try{
            new ExamBoard(lm121, "26/27", 3, calc);
        }catch (Exception e){
            System.out.println("semester 3 (expect error): "+e.getMessage());
        }

        ExamBoard board = new ExamBoard(lm121, "26/27", 1, calc);
        System.out.println("enrollments (expect 2): "+board.gatherEnrollments().size());

        good.addResult(new ModuleResult(cs1, Grade.A1, 1, teacher));
        good.addResult(new ModuleResult(cs2, Grade.B1, 1, teacher));
        weak.addResult(new ModuleResult(cs1, Grade.F, 1, teacher));
        System.out.println("complete (expect false): "+board.resultsComplete());

        try{
            board.evaluateStudents();
        }catch (Exception e){
            System.out.println("too early (expect error): "+e.getMessage());
        }

        weak.addResult(new ModuleResult(cs2, Grade.C3, 1, teacher));
        board.evaluateStudents();
        System.out.println("below min (expect 1): "+board.studentsBelowMin().size());
        System.out.print(board.generateReport());

        board.overrideDecision(weak, new ProgressionDecision(ProgressionStatus.REPEAT_MODULES, "board review"));
        System.out.println("override (expect REPEAT_MODULES): "+weak.getDecision().get().getStatus());
    }
}