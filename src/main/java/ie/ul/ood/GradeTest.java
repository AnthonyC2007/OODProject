package ie.ul.ood;

public class GradeTest {

    public static void main(String[] args){
        try{
            System.out.println(Grade.fromText("B4"));
        } catch (Exception e){
            System.out.println("Error" + e.getMessage());
        }

        System.out.println(Grade.D1.canBeCompensated());
        System.out.println(Grade.A2.countsTowardQca());
        System.out.println(Grade.A1.points());
        System.out.println(Grade.C2.isPass());

        try{
            System.out.println(Grade.fromText(null));
        }catch (Exception e){
            System.out.println("Error " + e.getMessage());
        }
    }



}
