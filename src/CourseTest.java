public class CourseTest {

    public static void main(String[] args){
        Course lm121 = new UndergraduateCourse("LM121", "Computer Science", 4, new Department());
        Course lm122 = new UndergraduateCourse("LM121", "Computer Science", 4, new Department());
        Course lm174 = new UndergraduateCourse("LM174", "AI and ML", 4, new Department());
        
        Module cs4096 = new Module("CS4096", "AI for games", 6, 1, new Faculty());
        Module cs4121 = new Module("CS4121", "Data Mining", 6, 2, new Faculty());
        Module ms4031 = new Module("MS4031", "Vector Analysis", 6, 1, new Faculty());
        Module ms1212 = new Module("MS1212", "Calculus 1", 6, 2, new Faculty());
        Enrollment enrollment1 = new Enrollment(new Student(), lm121, "26/27", 1, 1, false);
        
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
    }
}
