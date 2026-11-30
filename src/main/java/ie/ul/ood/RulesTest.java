package ie.ul.ood;

public class RulesTest {

    public static void main(String[] args){
        Faculty teacher = new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null);
        Department dept = new Department("D001", "Computer Science", "csdept", "password123", "CS", null, null);
        Course lm121 = new UndergraduateCourse("LM121", "Computer Science", 4, dept, 2.00);
        Student student = new Student("S001", "Test Student", "student", "password123", null);
        QcaCalculator calc = new QcaCalculator();

        Module cs1 = new Module("CS1001", "Programming", 6, 1, teacher);
        Module cs2 = new Module("CS1002", "Maths", 6, 1, teacher);
        lm121.addModule(1, cs1);
        lm121.addModule(1, cs2);

        //passed everything
        Enrollment pass = new Enrollment(student, lm121, "26/27", 1, 1, false);
        pass.addResult(new ModuleResult(cs1, Grade.B1, 1, teacher));
        pass.addResult(new ModuleResult(cs2, Grade.C3, 1, teacher));
        //D1 with a high QCA
        Enrollment d1High = new Enrollment(student, lm121, "26/27", 1, 1, false);
        d1High.addResult(new ModuleResult(cs1, Grade.A1, 1, teacher));
        d1High.addResult(new ModuleResult(cs2, Grade.D1, 1, teacher));
        //D1 with a low QCA
        Enrollment d1Low = new Enrollment(student, lm121, "26/27", 1, 1, false);
        d1Low.addResult(new ModuleResult(cs1, Grade.C3, 1, teacher));
        d1Low.addResult(new ModuleResult(cs2, Grade.D1, 1, teacher));
        //got an F
        Enrollment fail = new Enrollment(student, lm121, "26/27", 1, 1, false);
        fail.addResult(new ModuleResult(cs1, Grade.A1, 1, teacher));
        fail.addResult(new ModuleResult(cs2, Grade.F, 1, teacher));

        ProgressionRule qcaRule = new QcaThresholdRule(calc);
        System.out.println("qca pass (expect PROGRESSING): "+qcaRule.evaluate(pass).getStatus());
        System.out.println("qca low (expect REPEAT_YEAR): "+qcaRule.evaluate(d1Low).getStatus());

        ProgressionRule allRule = new AllModulesPassedRule();
        System.out.println("all passed (expect PROGRESSING): "+allRule.evaluate(pass).getStatus());
        System.out.println("D1 (expect REPEAT_MODULES): "+allRule.evaluate(d1High).getStatus());

        ProgressionRule compRule = new CompensationRule(calc);
        System.out.println("no fails (expect PROGRESSING): "+compRule.evaluate(pass).getStatus());
        System.out.println("D1 high QCA (expect PROGRESSING_WITH_COMPENSATION): "+compRule.evaluate(d1High).getStatus());
        System.out.println("D1 low QCA (expect REPEAT_MODULES): "+compRule.evaluate(d1Low).getStatus());
        System.out.println("F (expect REPEAT_MODULES): "+compRule.evaluate(fail).getStatus());

        try{
            new CompensationRule(null);
        }catch (Exception e){
            System.out.println("no calculator (expect error): "+e.getMessage());
        }
    }
}