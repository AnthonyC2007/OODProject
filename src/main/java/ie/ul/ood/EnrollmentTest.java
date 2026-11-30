package ie.ul.ood;

public class EnrollmentTest {

    public static void main(String[] args){
        Course lm121 = new UndergraduateCourse("lm121", "Computer Science", 4, new Department("D001", "Computer Science", "csdept", "password123", "CS", null, null), 2.00);
        Module cs4096 = new Module("cs4096", "Ai for games", 6, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        Module ms4013 = new Module("cs4013","Vector Analysis", 6, 2, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        Module ms4122 = new Module("cs4122", "Calculus 1", 6, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));

        lm121.addModule(1, cs4096);
        lm121.addModule(1, ms4013);
        lm121.addModule(1, ms4122);

        ModuleResult result1 = new ModuleResult(cs4096, Grade.A1, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        ModuleResult result2 = new ModuleResult(ms4013, Grade.B3, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        Enrollment student1 = new Enrollment(new Student("S001", "Test Student", "student", "password123", null), lm121, "25/26", 1, 1, false);

        try{
            student1.addResult(result1);
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            student1.addResult(result2);
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            student1.addResult(result1);
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            student1.addResult(null);
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            System.out.println(student1.results());
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            student1.results().add(result2);
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        System.out.println(student1.hasCompleteResults()); 

        System.out.println(student1.getDecision().isEmpty());

        try{
            student1.recordDecision(null);
        }catch(Exception e){
            System.out.println(e.getMessage());
        }

        try{
            student1.recordDecision(new ProgressionDecision(ProgressionStatus.PROGRESSING, "passed all modules"));
            System.out.println(student1.getDecision().isPresent());
        } catch(Exception e){
            System.out.println(e.getMessage());
        }

        ModuleResult result3 = new ModuleResult(ms4122, Grade.A2, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        student1.addResult(result3);
        System.out.println(student1.hasCompleteResults());

        try{
            student1.recordDecision(new ProgressionDecision(ProgressionStatus.PROGRESSING_WITH_COMPENSATION, "earned D1 but QCA was high enough"));
            System.out.println(student1.getDecision().isPresent());
        } catch(Exception e){
            System.out.println(e.getMessage());
        }

        try{
            student1.addResult(null);
        }catch (Exception e){
            System.out.println(e.getMessage());
        }


    }
}
