public class CourseTest {

    public static void main(String[] args){
        Course lm121 = new UndergraduateCourse("LM121", "Computer Science", 4, new Department());
        Module cs4096 = new Module("CS4096", "AI for games", 6, 1, new Faculty());
        Module cs4121 = new Module("CS4121", "Data Mining", 6, 2, new Faculty());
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
    }
}
