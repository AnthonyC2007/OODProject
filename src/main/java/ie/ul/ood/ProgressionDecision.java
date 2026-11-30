package ie.ul.ood;

/**
 * ProgressionDecision is a class containing a student's decision as to 
 * whether or not and how they will be progressing 
 */
public class ProgressionDecision {
    private final ProgressionStatus status;
    private final String reason; 

    /**
     * constructor for ProgressionDecision. also checks parameters
     * for validity and throws respective exceptions. 
     * @param status the progression outcome
     * @param reason why this outcome was given
     * @throws IllegalArgumentException if status is null or reason is blank
     */
    public ProgressionDecision(ProgressionStatus status, String reason){
        if(status == null){
            throw new IllegalArgumentException("The decision must have a status.");
        }
        if(reason == null || reason.isBlank()){
            throw new IllegalArgumentException("The decision must have a reason");
        }
        this.status = status; 
        //using .trim() to get rid of leading and trailing spaces
        this.reason = reason.trim(); 
    }

    /**
     * accessor method for status
     * @return status of the students progression
     */
    public ProgressionStatus getStatus(){
        return status; 
    }

    /**
     * accessor method for reason
     * @return the reason for the assigned progression status
     */
    public String getReason(){
        return reason;
    }

    /**
     * produces a string description of ProgressionDecision
     * @return string description of ProgressionDecision
     */
    @Override
    public String toString(){
        return "decision: status="+status+", reason="+reason;
    }
}
