/**
 * interface for when a class checks something about a student's 
 * enrollment for a study period and returns a decision 
 */
interface ProgressionRule {
    /**
     * function will evaluate some check
     * @param record the student's enrollment to evaluate
     * @returnthe decision this rule reaches 
     */
    public ProgressionDecision evaluate(Enrollment record);
}