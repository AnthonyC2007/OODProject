public class CompensationRule implements ProgressionRule{
    private QcaCalculator calculator; 

    public CompensationRule(QcaCalculator calculator){
        if(calculator == null){
            throw new IllegalArgumentException("Rule is missing QCA calculator");
        }
        this.calculator=calculator;
    }

    @Override 
    public ProgressionDecision evaluate(Enrollment record){
        String comp = "";
        String noComp = "";
        for(ModuleResult result : record.results()){
            if(!result.isPass()){
                String entry = result.getModule().getCode() + " (" + result.getGrade() + ") ";
                if(result.getGrade().canBeCompensated()){
                    comp += entry;
                } else {
                    noComp += entry; 
                }
            }
        }
        //now finally sorting to check w QCA
        if(!noComp.isEmpty()){
            return new ProgressionDecision(ProgressionStatus.REPEAT_MODULES, "Cannot compensate: " + noComp.trim());
        }
        if (comp.isEmpty()) {
            return new ProgressionDecision(ProgressionStatus.PROGRESSING, "No failed modules");
        }
        double qca = calculator.semesterQca(record);
        double minimum = record.getCourse().getMinimumQca();
        if (qca >= minimum) {
            return new ProgressionDecision(ProgressionStatus.PROGRESSING_WITH_COMPENSATION, "Compensated "+comp.trim()+" with QCA "+qca);
        }
        return new ProgressionDecision(ProgressionStatus.REPEAT_MODULES, "QCA "+qca+" too low to compensate "+comp.trim());
    }
}