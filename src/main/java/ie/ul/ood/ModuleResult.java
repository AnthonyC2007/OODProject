package ie.ul.ood;

/**
 * The grade a student received in one module on one attempt, and the
 * faculty member who submitted it.
 */
public class ModuleResult {

    private final Module module;
    private final Grade grade;
    private final int attemptNumber;
    private final Faculty submittedBy;

    /**
     * Creates a module result.
     *
     * @param module the module the result is for
     * @param grade the grade received
     * @param attemptNumber the attempt, 1 or 2
     * @param submittedBy the faculty member who submitted the result
     * @throws IllegalArgumentException if the module, grade or submitter is null,
     *         or the attempt number is not 1 or 2
     */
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

    /**
     * Calculates the quality points for this result: the grade's point value
     * multiplied by the module's credits.
     *
     * @return the quality points
     */
    public double qualityPoints(){
        return grade.points() * module.getCredits();
    }

    /**
     * Checks whether the grade is a pass.
     *
     * @return true if the grade is a pass
     */
    public boolean isPass(){
        return grade.isPass();
    }
    
    /**
     * Checks whether this result is included in QCA calculations.
     *
     * @return true if the grade counts toward QCA
     */
    public boolean countsTowardQca(){
        return grade.countsTowardQca();
    }

    /**
     * Gets the module the result is for.
     *
     * @return the module
     */
    public Module getModule(){
        return module;
    }

    /**
     * Gets the grade received.
     *
     * @return the grade
     */
    public Grade getGrade(){
        return grade;
    }

    /**
     * Gets which attempt this result is from.
     *
     * @return 1 or 2
     */
    public int getAttemptNumber(){
        return attemptNumber;
    }

    /**
     * Gets the faculty member who submitted the result.
     *
     * @return the submitter
     */
    public Faculty getSubmittedBy(){
        return submittedBy;
    }
    /**
     * Describes the result with its module code and grade.
     *
     * @return a description of the result
     */
    @Override
    public String toString(){
        return "Module: " + module.getCode() + " Grade: " + grade;
    }


}
