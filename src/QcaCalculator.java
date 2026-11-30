/**
 * Calculates QCA from student's grades in their modules
 */
public class QcaCalculator {
    /**
     * calculates the QCA for one period of study
     * 
     * @param record the enrollment to calculate QCA for
     * @return the QCA. will be 0 if no results available
     */
    public double semesterQca(Enrollment record) {
        double totalPoints = 0;
        int totalCredits = 0;
        for (ModuleResult m : record.results()) {
            if (m.countsTowardQca()) {
                totalPoints += m.qualityPoints();
                totalCredits += m.getModule().getCredits();
            }
        }
        if (totalCredits == 0) {
            return 0.0;
        }

        return totalPoints / totalCredits;
    }
}