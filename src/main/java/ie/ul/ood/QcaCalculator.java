package ie.ul.ood;

import java.util.List;
/**
 * Calculates QCA from student's grades in their modules
 */
public class QcaCalculator {
    /**
     * calculates the QCA for one period of study
     * 
     * @param record the student's enrollment to calculate QCA for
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
        return round(totalPoints / totalCredits);
    }

    /**
     * calculates the QCA over all periods of study
     * @param records the student's enrollment to calculate QCA for
     * @return the QCA. will be 0 if no results available
     */
    public double overallQca(List<Enrollment> records){
        double points = 0;
        int credits = 0; 
        for(Enrollment record : records){
            for (ModuleResult m : record.results()){
                if (m.countsTowardQca()) {
                    points += m.qualityPoints();
                    credits += m.getModule().getCredits();
                }
            }
        }
        if (credits == 0) {
            return 0.0;
        }
        return round(points / credits);
    }

    /**
     * calculates QCA for one year
     * @param records the student's enrollments
     * @param year the year of study for the QCA calculation
     * @return QCA. is 0 if no results available. 
     */
    public double yearQca(List<Enrollment> records, int year){
        double points = 0; 
        int credits = 0; 
        for(Enrollment record: records){
            if(record.getYearOfStudy() == year){
                for(ModuleResult m : record.results()){
                    if(m.countsTowardQca()){
                        points += m.qualityPoints();
                        credits += m.getModule().getCredits(); 
                    }
                }
            }
        }
        if(credits ==0){
            return 0.0; 
        }
        return round(points/credits);
    }

    /**
     * rounds a QCA to two decimal places, the way UL quotes QCA. Without this,
     * adding doubles gives values like 2.4000000000000004, and a QCA that should
     * be exactly on a threshold can land just below it
     * @param qca the unrounded QCA
     * @return the QCA rounded to two decimal places
     */
    private double round(double qca){
        return Math.round(qca * 100) / 100.0;
    }
}