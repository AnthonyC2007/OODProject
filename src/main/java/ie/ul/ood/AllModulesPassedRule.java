package ie.ul.ood;

/**
 * AllModulesPassedRule sees that every module for the given period of
 * study are passed. specific to postgraduate courses bc compensation
 * does not apply. 
 */
public class AllModulesPassedRule implements ProgressionRule {
    /**
     * checks that every module result in the enrollment is passed
     * @param record the student's enrollment to evaluate
     * @return PROGRESSING if all modules are passed. will be REPEAT_MODULES
     * otherwise and say the failed modules
     */
    @Override
    public ProgressionDecision evaluate(Enrollment record) {
        String failed = "";
        for (ModuleResult result : record.results()) {
            if (!result.isPass()) {
                failed += result.getModule().getCode() +" (" +result.getGrade()+") ";
            }
        }
        if (failed.isEmpty()) {
            return new ProgressionDecision(ProgressionStatus.PROGRESSING, "All modules passed");
        }
        return new ProgressionDecision(ProgressionStatus.REPEAT_MODULES,
                "Failed modules: " + failed.trim());
    }
}