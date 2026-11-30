package ie.ul.ood;

public class ModuleTest {

    public static void main(String[] args){

        Module module1 = new Module("cs4096", "AI for games", 6, 1,new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        System.out.println(module1);
        try{
            Module module2 = new Module(null,"Vector Analysis", 4, 2,new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        }catch(Exception e){
            System.out.println(e.getMessage());
        }
        try{
            Module module3 = new Module("ms1010",null, 4, 2,new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        }catch(Exception e){
            System.out.println(e.getMessage());
        }
        try{
            Module module4 = new Module("ms1010","Vector Analysis", 31, 2,new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        }catch(Exception e){
            System.out.println(e.getMessage());
        }
        try{
            Module module5 = new Module("ms1010","Vector Analysis", 4, 0,new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        }catch(Exception e){
            System.out.println(e.getMessage());
        }
        try{
            Module module6 = new Module("ms1010","Vector Analysis", 4, 1,null);
        }catch(Exception e){
            System.out.println(e.getMessage());
        }
    }

}
