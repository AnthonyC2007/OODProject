public class UndergraduateCourse extends Course {

    public UndergraduateCourse(String code, String name, int durationYears, Department department){
        super(code, name, durationYears, department);
    }
    @Override
    public String getLevel(){
        return "Undergraduate";
    }
}
