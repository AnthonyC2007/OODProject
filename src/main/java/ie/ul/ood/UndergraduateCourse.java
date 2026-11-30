package ie.ul.ood;

/**
 * An undergraduate degree programme, such as a four-year bachelor's degree.
 */
public final class UndergraduateCourse extends Course {

    /**
     * Creates an undergraduate course.
     *
     * @param code the course code, such as "LM121"
     * @param name the course name
     * @param durationYears how many years the course runs, from 1 to 5
     * @param department the department that runs the course
     * @param minimumQca the minimum cumulative QCA needed to progress, from 0 to 4.00
     * @throws IllegalArgumentException if any value is invalid, as for {@link Course}
     */
    public UndergraduateCourse(String code, String name, int durationYears, Department department, double minimumQca){
        super(code, name, durationYears, department, minimumQca);
        addRule(new QcaThresholdRule(new QcaCalculator()));
        addRule(new CompensationRule(new QcaCalculator()));
    }
    /**
     * Gets the level of the course.
     *
     * @return "Undergraduate"
     */
    @Override
    public String getLevel(){
        return "Undergraduate";
    }
}
