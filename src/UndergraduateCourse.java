public class UndergraduateCourse extends Course {

    public UndergraduateCourse(String code, String name, int durationYears, Department department, double minimumQca){
        super(code, name, durationYears, department, minimumQca);
    }
    @Override
    public String getLevel(){
        return "Undergraduate";
    }
    @Override 
    public String classifyAward(double qca){
        if(qca > 4.0 || qca < 0){
            throw new IllegalArgumentException("QCA is out of bounds (0 - 4) " + qca);
        }
        if(qca >= 3.30){
            return "First class honours (1.1)";
        }else if(qca >= 2.90){
            return "Second class honours grade 1 (2.1)";
        }else if(qca >= 2.50){
            return "Second class honours grade 2 (2.2)";
        }else if(qca >= 2.00){
            return "Third class honours";
        }
        return "No award given";
    }

}
