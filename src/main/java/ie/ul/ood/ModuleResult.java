package ie.ul.ood;

public class ModuleResult {

    private final Module module;
    private final Grade grade;
    private final int attemptNumber;
    private final Faculty submittedBy;

    public ModuleResult(Module module, Grade grade, int attemptNumber, Faculty submittedBy){
        if(module == null){
            throw new IllegalArgumentException("Result must belong to a module ");
        }
        if(grade == null){
            throw new IllegalArgumentException("A result must have a grade ");
        }
        if(attemptNumber <= 0 || attemptNumber >= 3){
            throw new IllegalArgumentException("Invalid attempt number (between either 1 or 2) " + attemptNumber);
        }
        if(submittedBy == null){
            throw new IllegalArgumentException("Module result must be submitted by a faculty member ");
        }
        this.module = module;
        this.grade = grade;
        this.attemptNumber = attemptNumber;
        this.submittedBy = submittedBy;
    }

    public double qualityPoints(){
        return grade.points() * module.getCredits();
    }

    public boolean isPass(){
        return grade.isPass();
    }
    
    public boolean countsTowardQca(){
        return grade.countsTowardQca();
    }

    public Module getModule(){
        return module;
    }

    public Grade getGrade(){
        return grade;
    }

    public int getAttemptNumber(){
        return attemptNumber;
    }

    public Faculty getSubmittedBy(){
        return submittedBy;
    }
    @Override
    public String toString(){
        return "Module: " + module.getCode() + " Grade: " + grade;
    }


}
