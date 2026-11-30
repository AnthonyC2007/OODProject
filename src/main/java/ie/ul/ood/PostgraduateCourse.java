package ie.ul.ood;

public class PostgraduateCourse extends Course{

    public PostgraduateCourse(String code, String name, int durationYears, Department department, double minimumQca){
        super(code, name, durationYears, department, minimumQca);
    }

    @Override 
    public String getLevel(){
        return "Postgraduate";
    }

}
