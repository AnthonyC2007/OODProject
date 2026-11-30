package ie.ul.ood;

public class UndergraduateCourse extends Course {

    public UndergraduateCourse(String code, String name, int durationYears, Department department, double minimumQca){
        super(code, name, durationYears, department, minimumQca);
    }
    @Override
    public String getLevel(){
        return "Undergraduate";
    }
}
