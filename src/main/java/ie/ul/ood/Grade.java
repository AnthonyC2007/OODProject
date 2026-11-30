package ie.ul.ood;

/**
 * The grades a student can receive in a module, from the UL Handbook of
 * Academic Regulations 2026/27. Each grade carries its quality point value
 * and whether it is a pass, can be compensated, and counts toward QCA.
 */
public enum Grade {
    A1(4.00, true, false, true),
    A2(3.60, true, false, true),
    B1(3.20, true, false, true),
    B2(3.00, true, false, true),
    B3(2.80, true, false, true),
    C1(2.60, true, false, true),
    C2(2.40, true, false, true),
    C3(2.00, true, false, true),
    D1(1.60, false, true, true), //D1 is a fail however can be compensatable passes if QCA meets requirements (will be decided in Compensation Rule)
    F(0.00, false, false, true),
    NG(0.00, false, false, true);

    private final double pointValue;
    private final boolean pass;
    private final boolean compensatable;
    private final boolean countsTowardQca;

    Grade (double pointValue, boolean pass, boolean compensatable, boolean countsTowardQca){
        this.pointValue = pointValue;
        this.pass = pass;
        this.compensatable = compensatable;
        this.countsTowardQca = countsTowardQca;
    }

    /**
     * Gets the quality points this grade is worth per credit.
     *
     * @return the point value, from 0.00 to 4.00
     */
    public double points(){
        return pointValue;
    }

    /**
     * Checks whether this grade is a pass.
     *
     * @return true if the grade is C3 or better
     */
    public boolean isPass(){
        return pass;
    }

    /**
     * Checks whether this failing grade can be compensated, so the module
     * still earns credit if the student's QCA is high enough.
     *
     * @return true if the grade can be compensated
     */
    public boolean canBeCompensated(){
        return compensatable;
    }

    /**
     * Checks whether this grade is included in QCA calculations.
     *
     * @return true if the grade counts toward QCA
     */
    public boolean countsTowardQca(){
        return countsTowardQca;
    }

    /**
     * Converts text such as "a1" or " B2 " into a grade. Case and
     * surrounding spaces are ignored.
     *
     * @param text the grade code to convert
     * @return the matching grade
     * @throws IllegalArgumentException if the text is null, blank or not a known grade
     */
    public static Grade fromText(String text){
        if(text == null || text.isBlank()){
            throw new IllegalArgumentException("Grade is missing");
        }
        text = text.trim();
        text = text.toUpperCase();

        for(Grade grade : Grade.values()){ //.values returns an array of every constant in the enum
            if((grade.name()).equals(text)){
                return grade;
            }
        }
        throw new IllegalArgumentException(" Unknown grade: " + text);
    }
}
