package ie.ul.ood;

public class Module {

    private final String code;
    private final String name;
    private final int credits;
    private final int semester;
    private final Faculty teacher;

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

    public String getCode(){
        return code;
    }

    public int getCredits(){
        return credits;
    }

    public String getName(){
        return name;
    }

    public int getSemester(){
        return semester;
    }

    public Faculty getTeacher(){
        return teacher;
    }
    @Override
    public String toString(){
        return "module code: " + code + " module name: " + name + " credits: " + credits + " semester: " + semester + " teacher: " + teacher; //will include a teacher variable when it exists
    }

}
