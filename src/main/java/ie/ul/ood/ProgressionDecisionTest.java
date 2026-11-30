package ie.ul.ood;

public class ProgressionDecisionTest {

    public static void main(String[] args){
        ProgressionDecision d = new ProgressionDecision(ProgressionStatus.PROGRESSING, "passed all modules");
        System.out.println("status (expect PROGRESSING): "+d.getStatus());
        System.out.println("reason (expect passed all modules): "+d.getReason());

        try{
            new ProgressionDecision(null, "passed all modules");
        }catch (Exception e){
            System.out.println("no status (expect error): "+e.getMessage());
        }
        try{
            new ProgressionDecision(ProgressionStatus.PROGRESSING, "   ");
        }catch (Exception e){
            System.out.println("blank reason (expect error): "+e.getMessage());
        }
    }
}