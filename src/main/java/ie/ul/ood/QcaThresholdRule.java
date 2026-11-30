package ie.ul.ood;

import java.util.ArrayList;
import java.util.List;

/**
 * QcaThresholdRule is a progression rule that checks if a student's cumulative QCA
 * to date meets the minimum QCA for their course (Handbook 2026/27, section 1.5.3)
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
     * Checks the student's cumulative QCA, across this study period and every
     * earlier one on the same course, against the course's minimum QCA.
     * @param record the student's enrollment to evaluate
     * @return PROGRESSING if QCA meets the minimum. otherwise it's REPEAT_YEAR
     */
    @Override
    public ProgressionDecision evaluate(Enrollment record) {
        double qca = calculator.overallQca(enrollmentsToDate(record));
        double minimum = record.getCourse().getMinimumQca();
        if (qca >= minimum) {
            return new ProgressionDecision(ProgressionStatus.PROGRESSING, "Cumulative QCA "+ qca+ " meets the minimum of "+ minimum);
        }
        return new ProgressionDecision(ProgressionStatus.REPEAT_YEAR, "Cumulative QCA "+ qca +" is below the minimum of " + minimum);
    }

    /**
     * collects this enrollment and the same student's earlier enrollments on the course
     * @param record the enrollment being evaluated
     * @return the enrollments up to and including this one
     */
    private List<Enrollment> enrollmentsToDate(Enrollment record) {
        List<Enrollment> toDate = new ArrayList<>();
        toDate.add(record);
        for (Enrollment e : record.getCourse().enrollments()) {
            if (e != record && e.getStudent() == record.getStudent() && isEarlier(e, record)) {
                toDate.add(e);
            }
        }
        return toDate;
    }

    /**
     * checks if one study period comes before another, by academic year then semester
     * @param a the first enrollment
     * @param b the second enrollment
     * @return true if a is earlier than b
     */
    private boolean isEarlier(Enrollment a, Enrollment b) {
        int byYear = a.getAcademicYear().compareTo(b.getAcademicYear());
        if (byYear != 0) {
            return byYear < 0;
        }
        return a.getSemester() < b.getSemester();
    }
}
