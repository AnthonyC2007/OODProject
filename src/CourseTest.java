import java.util.List;
import java.util.ArrayList;
public class CourseTest {

    public static void main(String[] args){
        
        Course lm121 = new UndergraduateCourse("LM121", "Computer Science", 4, new Department(), 2.00);
        Course lm122 = new UndergraduateCourse("LM121", "Computer Science", 4, new Department(), 2.00);
        Course lm174 = new PostgraduateCourse("LM174", "AI and ML", 2, new Department(), 2.00);
        
        Module cs4096 = new Module("CS4096", "AI for games", 6, 1, new Faculty());
        Module cs4121 = new Module("CS4121", "Data Mining", 6, 2, new Faculty());
        Module ms4031 = new Module("MS4031", "Vector Analysis", 6, 1, new Faculty());
        Module ms1212 = new Module("MS1212", "Calculus 1", 6, 2, new Faculty());
        Enrollment enrollment1 = new Enrollment(new Student(), lm121, "26/27", 1, 1, false);
        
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
            UndergraduateCourse lm100 = new UndergraduateCourse("LM100", "Arts", 4, new Department(), -0.01);
        }catch(Exception e){
            System.out.println(e.getMessage());
        }
        try{
            UndergraduateCourse lm100 = new UndergraduateCourse("LM100", "Arts", 4, new Department(), 4.01);
        }catch(Exception e){
            System.out.println(e.getMessage());
        }

        for(Course course : courses){
            System.out.println(course.getLevel());
            System.out.println(course.classifyAward(3.30));
        }
    }
}
