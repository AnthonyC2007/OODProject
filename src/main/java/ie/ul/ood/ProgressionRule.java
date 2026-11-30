package ie.ul.ood;

/**
 * interface for when a class checks something about a student's 
 * enrollment for a study period and returns a decision 
 */
public interface ProgressionRule {
    /**
     * method checks this rule against student's result for a period of study
     * @param record the student's enrollment to evaluate
     * @return the decision this rule reaches 
     */
    public ProgressionDecision evaluate(Enrollment record);
}
