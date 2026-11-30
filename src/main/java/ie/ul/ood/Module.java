package ie.ul.ood;

/**
 * A module taught in one semester, with a code, name, credit value and
 * the faculty member who teaches it.
 */
public class Module {

    private final String code;
    private final String name;
    private final int credits;
    private final int semester;
    private final Faculty teacher;

    /**
     * Creates a module. The code is stored in upper case and the code and
     * name are trimmed.
     *
     * @param code the module code, such as "CS4013"
     * @param name the module name
     * @param credits the credit value, from 1 to 30
     * @param semester the semester it runs in, 1 or 2
     * @param teacher the faculty member who teaches it
     * @throws IllegalArgumentException if the code or name is null or blank, the
     *         credits or semester are out of range, or the teacher is null
     */
    public Module(String code, String name, int credits, int semester, Faculty teacher){
        if(code == null || code.isBlank()){
            throw new IllegalArgumentException("Module must have a code");
        }
        if(name == null || name.isBlank()){
            throw new IllegalArgumentException("Module must have a name");
        }
        if(credits <= 0 || credits > 30){
            throw new IllegalArgumentException("Invalid credits for this module (between 1 and 30) " + credits);
        }
        if(semester <= 0 || semester > 2){
            throw new IllegalArgumentException("The module must be in a specific semester (either 1 or 2) " + semester);
        }
        if(teacher == null){
            throw new IllegalArgumentException("Module must have a teacher");
        }
        this.code = code.trim().toUpperCase();
        this.name = name.trim();
        this.credits = credits;
        this.semester = semester;
        this.teacher = teacher;
    }

    /**
     * Gets the module code.
     *
     * @return the code in upper case
     */
    public String getCode(){
        return code;
    }

    /**
     * Gets the credit value of the module.
     *
     * @return the credits, from 1 to 30
     */
    public int getCredits(){
        return credits;
    }

    /**
     * Gets the module name.
     *
     * @return the name
     */
    public String getName(){
        return name;
    }

    /**
     * Gets the semester the module runs in.
     *
     * @return 1 or 2
     */
    public int getSemester(){
        return semester;
    }

    /**
     * Gets the faculty member who teaches the module.
     *
     * @return the teacher
     */
    public Faculty getTeacher(){
        return teacher;
    }
    /**
     * Describes the module with its code, name, credits, semester and teacher.
     *
     * @return a description of the module
     */
    @Override
    public String toString(){
        return "module code: " + code + " module name: " + name + " credits: " + credits + " semester: " + semester + " teacher: " + teacher; //will include a teacher variable when it exists
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Module other)) {
            return false;
        }
        return code.equals(other.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }
}
