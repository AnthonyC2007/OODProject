package ie.ul.ood;

/**
 * A taught postgraduate programme, such as a one-year master's degree.
 */
public final class PostgraduateCourse extends Course{

    /**
     * Creates a postgraduate course.
     *
     * @param code the course code
     * @param name the course name
     * @param durationYears how many years the course runs, from 1 to 5
     * @param department the department that runs the course
     * @param minimumQca the minimum cumulative QCA needed to progress, from 0 to 4.00
     * @throws IllegalArgumentException if any value is invalid, as for {@link Course}
     */
    public PostgraduateCourse(String code, String name, int durationYears, Department department, double minimumQca){
        super(code, name, durationYears, department, minimumQca);
        addRule(new QcaThresholdRule(new QcaCalculator()));
        addRule(new AllModulesPassedRule());
    }

    /**
     * Gets the level of the course.
     *
     * @return "Postgraduate"
     */
    @Override 
    public String getLevel(){
        return "Postgraduate";
    }

}
