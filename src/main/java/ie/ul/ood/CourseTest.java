package ie.ul.ood;

import java.util.List;
import java.util.ArrayList;
public class CourseTest {

    public static void main(String[] args){
        
        Course lm121 = new UndergraduateCourse("LM121", "Computer Science", 4, new Department("D001", "Computer Science", "csdept", "password123", "CS", null, null), 2.00);
        Course lm122 = new UndergraduateCourse("LM121", "Computer Science", 4, new Department("D001", "Computer Science", "csdept", "password123", "CS", null, null), 2.00);
        Course lm174 = new PostgraduateCourse("LM174", "AI and ML", 2, new Department("D001", "Computer Science", "csdept", "password123", "CS", null, null), 2.00);
        
        Module cs4096 = new Module("CS4096", "AI for games", 6, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        Module cs4121 = new Module("CS4121", "Data Mining", 6, 2, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        Module ms4031 = new Module("MS4031", "Vector Analysis", 6, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        Module ms1212 = new Module("MS1212", "Calculus 1", 6, 2, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        Enrollment enrollment1 = new Enrollment(new Student("S001", "Test Student", "student", "password123", null), lm121, "26/27", 1, 1, false);
        
        List<Course> courses = new ArrayList<>();
        courses.add(lm121);
        courses.add(lm174);

        try{
            lm121.addModule(1, cs4096);
        }catch (Exception e) {
            System.out.println(e.getMessage());
        }
        try{
            lm121.addModule(1, cs4121);
        }catch (Exception e) {
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(lm121.modulesFor(1,1));
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(lm121.modulesFor(1,2));
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(lm121.modulesFor(2,1));
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            lm121.addModule(0, ms4031);
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            lm121.addModule(5, ms1212);
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(lm121.modulesFor(0, 1));
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(lm121.modulesFor(5, 1));
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(lm121.modulesFor(1, 3));
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            lm121.addModule(2, cs4096);
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(lm121.getLevel());
        }catch (Exception e){
            System.out.println(e.getMessage());
        }

        try{
            lm121.addEnrollment(null);
        }catch(Exception e){
            System.out.println(e.getMessage());
        }
        try{
            lm121.addEnrollment(enrollment1);
        }catch(Exception e){
            System.out.println(e.getMessage());
        }
        try{
            lm121.addEnrollment(enrollment1);
        }catch(Exception e){
            System.out.println(e.getMessage());
        }
        try{
            lm122.addEnrollment(enrollment1);
        }catch(Exception e){
            System.out.println(e.getMessage());
        }

        try{
            lm121.enrollments().add(enrollment1);
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        System.out.println(lm121.enrollments().size());


        try{
            System.out.println(lm121.classifyAward(3.30));
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(lm121.classifyAward(2.90));
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(lm121.classifyAward(2.50));
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(lm121.classifyAward(2.00));
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(lm121.classifyAward(3.29));
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(lm121.classifyAward(2.89));
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(lm121.classifyAward(2.49));
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(lm121.classifyAward(1.99));
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(lm121.classifyAward(4.00));
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(lm121.classifyAward(0.00));
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(lm121.classifyAward(-0.01));
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(lm121.classifyAward(4.01));
        }catch (Exception e){
            System.out.println(e.getMessage());
        }

        System.out.println(lm121.getMinimumQca());

        try{
            UndergraduateCourse lm100 = new UndergraduateCourse("LM100", "Arts", 4, new Department("D001", "Computer Science", "csdept", "password123", "CS", null, null), -0.01);
        }catch(Exception e){
            System.out.println(e.getMessage());
        }
        try{
            UndergraduateCourse lm100 = new UndergraduateCourse("LM100", "Arts", 4, new Department("D001", "Computer Science", "csdept", "password123", "CS", null, null), 4.01);
        }catch(Exception e){
            System.out.println(e.getMessage());
        }

        for(Course course : courses){
            System.out.println(course.getLevel());
            System.out.println(course.classifyAward(3.30));
        }

        Course lm133 = new Course("LM133", "Software Development", 4, new Department("D001", "Computer Science", "csdept", "password123", "CS", null, null), 2.0){
            @Override
            public String getLevel(){
                return "Test";
            }
        };
        Module cs4141 = new Module("CS4141", "Introduction to programming", 6, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        lm133.addModule(1, cs4141);
        Enrollment complete133 = new Enrollment(new Student("S001", "Test Student", "student", "password123", null), lm133, "26/27", 1, 1, false);
        complete133.addResult(new ModuleResult(cs4141, Grade.A2, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null)));
        Enrollment incomplete133 = new Enrollment(new Student("S001", "Test Student", "student", "password123", null), lm133, "26/27", 1, 1, false);
        
        ProgressionRule alwaysProgress = record -> new ProgressionDecision(ProgressionStatus.PROGRESSING, "test: progress");
        ProgressionRule alwaysRepeat = record -> new ProgressionDecision(ProgressionStatus.REPEAT_YEAR, "test: repeat year");

        try{
            lm133.evaluateProgression(complete133);
        }catch(Exception e){
            System.out.println("no rules (expect error): " + e.getMessage());
        }
        try{
            lm133.addRule(null);
        }catch(Exception e){
            System.out.println("null rule (expect error): " + e.getMessage());
        }

        lm133.addRule(alwaysProgress);
        System.out.println("one PROGRESSING rule (expect PROGRESSING): " + lm133.evaluateProgression(complete133).getStatus());

        try{
            lm133.addRule(alwaysProgress);
        }catch(Exception e){
            System.out.println("same rule twice (expect error): " + e.getMessage());
        }

        lm133.addRule(alwaysRepeat);
        System.out.println("PROGRESSING + REPEAT_YEAR (expect REPEAT_YEAR): " + lm133.evaluateProgression(complete133).getStatus());

        Course lm134 = new Course("LM134", "Reversed Rules", 4, new Department("D001", "Computer Science", "csdept", "password123", "CS", null, null), 2.00){
            @Override
            public String getLevel(){
                return "Test";
            }
        };
        lm134.addModule(1, cs4141);
        Enrollment complete134 = new Enrollment(new Student("S001", "Test Student", "student", "password123", null), lm134, "26/27", 1, 1, false);
        complete134.addResult(new ModuleResult(cs4141, Grade.B1, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null)));
        lm134.addRule(alwaysRepeat);
        lm134.addRule(alwaysProgress);
        System.out.println("REPEAT_YEAR + PROGRESSING (expect REPEAT_YEAR): " + lm134.evaluateProgression(complete134).getStatus());

        System.out.println("decision recorded by Course? (expect false): " + complete133.getDecision().isPresent());

        try{
            lm133.evaluateProgression(null);
        }catch(Exception e){
            System.out.println("null enrollment (expect error): " + e.getMessage());
        }
        try{
            lm133.evaluateProgression(complete134);
        }catch(Exception e){
            System.out.println("other course's enrollment (expect error): " + e.getMessage());
        }
        try{
            lm133.evaluateProgression(incomplete133);
        }catch(Exception e){
            System.out.println("incomplete results (expect error): " + e.getMessage());
        }

        Course lm135 = new UndergraduateCourse("LM135", "Real Rules UG", 4, new Department("D001", "Computer Science", "csdept", "password123", "CS", null, null), 2.00);
        Course lm136 = new PostgraduateCourse("LM136", "Real Rules PG", 1, new Department("D001", "Computer Science", "csdept", "password123", "CS", null, null), 2.00);
        Module cs4142 = new Module("CS4142", "Data Structures", 6, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        lm135.addModule(1, cs4141);
        lm135.addModule(1, cs4142);
        lm136.addModule(1, cs4141);
        lm136.addModule(1, cs4142);
        Enrollment ugWithD1 = new Enrollment(new Student("S001", "Test Student", "student", "password123", null), lm135, "26/27", 1, 1, false);
        ugWithD1.addResult(new ModuleResult(cs4141, Grade.B1, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null)));
        ugWithD1.addResult(new ModuleResult(cs4142, Grade.D1, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null)));
        Enrollment pgWithD1 = new Enrollment(new Student("S001", "Test Student", "student", "password123", null), lm136, "26/27", 1, 1, false);
        pgWithD1.addResult(new ModuleResult(cs4141, Grade.B1, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null)));
        pgWithD1.addResult(new ModuleResult(cs4142, Grade.D1, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null)));
        System.out.println("undergraduate B1 + D1 (expect PROGRESSING_WITH_COMPENSATION): " + lm135.evaluateProgression(ugWithD1).getStatus());
        System.out.println("postgraduate B1 + D1 (expect REPEAT_MODULES): " + lm136.evaluateProgression(pgWithD1).getStatus());
    }
}
