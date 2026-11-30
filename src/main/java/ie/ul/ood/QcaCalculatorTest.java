package ie.ul.ood;

import java.util.List;

public class QcaCalculatorTest {

    public static void main(String[] args){
        Faculty teacher = new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null);
        Department dept = new Department("D001", "Computer Science", "csdept", "password123", "CS", null, null);
        Course lm121 = new UndergraduateCourse("LM121", "Computer Science", 4, dept, 2.00);
        Student student = new Student("S001", "Test Student", "student", "password123", null);
        QcaCalculator calc = new QcaCalculator();

        Module cs1 = new Module("CS1001", "Programming", 6, 1, teacher);
        Module cs2 = new Module("CS1002", "Maths", 6, 1, teacher);
        Module cs3 = new Module("CS1003", "Databases", 6, 2, teacher);
        Module cs4 = new Module("CS2001", "Networks", 6, 1, teacher);
        lm121.addModule(1, cs1);
        lm121.addModule(1, cs2);
        lm121.addModule(1, cs3);
        lm121.addModule(2, cs4);

        Enrollment y1s1 = new Enrollment(student, lm121, "26/27", 1, 1, false);
        Enrollment y1s2 = new Enrollment(student, lm121, "26/27", 1, 2, false);
        Enrollment y2s1 = new Enrollment(student, lm121, "27/28", 2, 1, false);

        System.out.println("no results (expect 0.0): "+calc.semesterQca(y1s1));

        y1s1.addResult(new ModuleResult(cs1, Grade.B1, 1, teacher));
        y1s1.addResult(new ModuleResult(cs2, Grade.C3, 1, teacher));
        y1s2.addResult(new ModuleResult(cs3, Grade.A1, 1, teacher));
        y2s1.addResult(new ModuleResult(cs4, Grade.C3, 1, teacher));
        List<Enrollment> all = List.of(y1s1, y1s2, y2s1);

        System.out.println("semester (expect 2.6): "+calc.semesterQca(y1s1));
        System.out.println("year 1 (expect 3.07): "+calc.yearQca(all, 1));
        System.out.println("year 2 (expect 2.0): "+calc.yearQca(all, 2));
        System.out.println("overall (expect 2.8): "+calc.overallQca(all));
        System.out.println("empty list (expect 0.0): "+calc.overallQca(List.of()));
    }
}