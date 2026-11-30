package ie.ul.ood;

public class ModuleResultTest {

    public static void main(String[] args){
        try{
            ModuleResult result1 = new ModuleResult(new Module("CS3023", "Data Mining", 6, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null)), Grade.B1, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
            System.out.println(result1.qualityPoints());
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            ModuleResult result2 = new ModuleResult(new Module("CS3023", "Data Mining", 6, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null)), Grade.D1, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
            System.out.println(result2.isPass());
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            ModuleResult result3 = new ModuleResult(new Module("CS3023", "Data Mining", 6, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null)), Grade.A1, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
            System.out.println(result3.isPass());
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            ModuleResult result4 = new ModuleResult(null, Grade.A1, 3, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
            System.out.println(result4.isPass());
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            ModuleResult result5 = new ModuleResult(new Module("CS3023", "Data Mining", 6, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null)), null, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
            System.out.println(result5.isPass());
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            ModuleResult result6 = new ModuleResult(new Module("CS3023", "Data Mining", 6, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null)), Grade.A1, 1, null);
            System.out.println(result6.isPass());
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            ModuleResult result7 = new ModuleResult(new Module("CS3023", "Data Mining", 6, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null)), Grade.A1, 3, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
            System.out.println(result7.isPass());
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
    }

}
