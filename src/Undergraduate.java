public class Undergraduate extends Course {

    public Undergraduate(String code, String name, int durationYears, Department department){
        super(code, name, durationYears, department);
    }
    @Override
    public String getLevel(){
        return "Undergraduate";
    }
}
