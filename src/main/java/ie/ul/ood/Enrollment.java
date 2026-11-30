package ie.ul.ood;

import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
public class Enrollment {
    
    private final Student student;
    private final Course course;
    private final String academicYear;
    private final int yearOfStudy;
    private final int semester;
    private final boolean repeat;
    private final List<ModuleResult> results = new ArrayList<>();
    private ProgressionDecision decision;

    public Enrollment(Student student, Course course, String academicYear, int yearOfStudy, int semester, boolean repeat){
        if(student == null){
            throw new IllegalArgumentException("Must have a student for enrollment");
        }
        if(course == null){
            throw new IllegalArgumentException("Must have a course for enrollment");
        }
        if(academicYear == null || academicYear.isBlank()){
            throw new IllegalArgumentException("Must be a part of an academicYear:");
        }
        if(yearOfStudy < 1 || yearOfStudy > course.getDurationYears()){
            throw new IllegalArgumentException("Year is of study is out of bounds (1 - " + course.getDurationYears() + ") " + yearOfStudy);
        }
        if(semester < 1 || semester > 2){
            throw new IllegalArgumentException("Semester must be either 1 or 2: " + semester);
        }
        this.student = student;
        this.course = course;
        this.academicYear = academicYear.trim();
        this.yearOfStudy = yearOfStudy;
        this.semester = semester;
        this.repeat = repeat;
    }

    public void addResult(ModuleResult result){
        if(decision != null){
            throw new IllegalStateException("Cannot add results when a decision has been made");
        }
        if(result == null){
            throw new IllegalArgumentException("No results given to use");
        }
        if(!course.modulesFor(yearOfStudy, semester).contains(result.getModule())){
            throw new IllegalArgumentException(result.getModule().getCode() + " is not part of " + course.getCode() + " in year " + yearOfStudy + ", semester " + semester);
        }
        for(ModuleResult moduleResult : results){
            if(moduleResult.getModule().equals(result.getModule())){
                throw new IllegalStateException("Already existing grade for this module: " + result.getModule().getCode());
            }
        }
        results.add(result);
    }

    public List<ModuleResult> results(){
        return List.copyOf(results);
    }

    public boolean hasCompleteResults(){
        List<Module> modules = course.modulesFor(yearOfStudy, semester);
        for(Module module : modules){
            boolean found = false;
            for(ModuleResult moduleResult : results){
                if(moduleResult.getModule().equals(module)){
                    found = true;
                }
            }
            if(!found){
                return false;
            }
        }
        return true;
    }

    public void recordDecision(ProgressionDecision decision){
        if(decision == null){
            throw new IllegalArgumentException("Decision must not be null");
        }
        if(!hasCompleteResults()){
            throw new IllegalStateException("Not all required modules have results for decision");
        }
        this.decision = decision;
    }

    public Optional<ProgressionDecision> getDecision(){
        return Optional.ofNullable(decision);
    }

    public Student getStudent(){
        return student;
    }

    public String getAcademicYear(){
        return academicYear;
    }

    public boolean isRepeat(){
        return repeat;
    }

    public Course getCourse(){
        return course;
    }

    public int getYearOfStudy(){
        return yearOfStudy;
    }

    public int getSemester(){
        return semester;
    }

    @Override
    public String toString(){
        return course.getCode() + " Y" + yearOfStudy + "S" + semester + " " + academicYear + (repeat ? " (repeat)" : "");      
    }
}
