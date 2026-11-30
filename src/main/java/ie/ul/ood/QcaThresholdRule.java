package ie.ul.ood;

/**
 * caThresholdRule is a progression rule that checks if a student's QCA for a study period
 * meets minimum QCA according to their course
 */
public class QcaThresholdRule implements ProgressionRule {
    private final QcaCalculator calculator;

    /**
     * Creates a QCA threshold rule.
     * @param calculator used to work out the student's QCA
     * @throws IllegalArgumentException if calculator is null
     */
    public QcaThresholdRule(QcaCalculator calculator) {
        if (calculator == null) {
            throw new IllegalArgumentException("Rule needs a QCA calculator");
        }
        this.calculator = calculator;
    }

    /**
     * Checks the student's semester QCA against their course's minimum QCA.
     * @param record the student's enrollment to evaluate
     * @return PROGRESSING if QCA meets the minimum. otherwise it's REPEAT_YEAR
     */
    @Override
    public ProgressionDecision evaluate(Enrollment record) {
        double qca = calculator.semesterQca(record);
        double minimum = record.getCourse().getMinimumQca();
        if (qca >= minimum) {
            return new ProgressionDecision(ProgressionStatus.PROGRESSING, "QCA "+ qca+ " meets the minimum of "+ minimum);
        }
        return new ProgressionDecision(ProgressionStatus.REPEAT_YEAR, "QCA "+ qca +" is below the minimum of " + minimum);
    }
}