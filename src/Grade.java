public enum Grade {
    A1(4.00, true, false, true),
    A2(3.60, true, false, true),
    B1(3.20, true, false, true),
    B2(3.00, true, false, true),
    B3(2.80, true, false, true),
    C1(2.60, true, false, true),
    C2(2.40, true, false, true),
    C3(2.00, true, false, true),
    D1(1.60, false, true, true), //D1 & D2 are fails however can be compensatable passes 
    D2(1.20, false, true, true),//if QCA meets requirements (will be decided in Compensation Rule)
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

    public double points(){
        return pointValue;
    }

    public boolean isPass(){
        return pass;
    }

    public boolean canBeCompensated(){
        return compensatable;
    }

    public boolean countsTowardQca(){
        return countsTowardQca;
    }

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
