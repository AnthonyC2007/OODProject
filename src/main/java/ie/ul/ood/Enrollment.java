package ie.ul.ood;

import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
/**
 * A student's registration on a course for one study period: one academic
 * year, year of study and semester. It holds the module results for that
 * period and, once the exam board has met, its progression decision.
 */
public class Enrollment {
    
    private final Student student;
    private final Course course;
    private final String academicYear;
    private final int yearOfStudy;
    private final int semester;
    private final boolean repeat;
    private final List<ModuleResult> results = new ArrayList<>();
    private ProgressionDecision decision;

    /**
     * Creates an enrollment with no results and no decision yet.
     *
     * @param student the student being enrolled
     * @param course the course they are enrolled on
     * @param academicYear the academic year, such as "25/26"
     * @param yearOfStudy the year of the course, from 1 to the course's duration
     * @param semester the semester, 1 or 2
     * @param repeat true if the student is repeating this period
     * @throws IllegalArgumentException if the student, course or academic year is
     *         missing, or the year of study or semester is out of range
     */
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

    /**
     * Adds a module result to this enrollment. Only modules that the course
     * runs in this year and semester are accepted, with one result per module.
     *
     * @param result the result to add
     * @throws IllegalStateException if a decision has already been recorded, or
     *         the module already has a result
     * @throws IllegalArgumentException if the result is null, or its module is not
     *         part of the course in this year and semester
     */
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

    /**
     * Gets the results recorded so far.
     *
     * @return an unmodifiable copy of the results
     */
    public List<ModuleResult> results(){
        return List.copyOf(results);
    }

    /**
     * Checks whether every module the course runs in this year and semester
     * has a result.
     *
     * @return true if no results are missing
     */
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

    /**
     * Records the exam board's progression decision. After this, no more
     * results can be added. Recording again replaces the earlier decision.
     *
     * @param decision the decision to record
     * @throws IllegalArgumentException if the decision is null
     * @throws IllegalStateException if any module is still missing a result
     */
    public void recordDecision(ProgressionDecision decision){
        if(decision == null){
            throw new IllegalArgumentException("Decision must not be null");
        }
        if(!hasCompleteResults()){
            throw new IllegalStateException("Not all required modules have results for decision");
        }
        this.decision = decision;
    }

    /**
     * Gets the progression decision, if one has been recorded.
     *
     * @return the decision, or an empty Optional while it is still pending
     */
    public Optional<ProgressionDecision> getDecision(){
        return Optional.ofNullable(decision);
    }

    /**
     * Gets the enrolled student.
     *
     * @return the student
     */
    public Student getStudent(){
        return student;
    }

    /**
     * Gets the academic year.
     *
     * @return the academic year, such as "25/26"
     */
    public String getAcademicYear(){
        return academicYear;
    }

    /**
     * Checks whether the student is repeating this period.
     *
     * @return true if this is a repeat
     */
    public boolean isRepeat(){
        return repeat;
    }

    /**
     * Gets the course this enrollment is on.
     *
     * @return the course
     */
    public Course getCourse(){
        return course;
    }

    /**
     * Gets the year of the course.
     *
     * @return the year of study
     */
    public int getYearOfStudy(){
        return yearOfStudy;
    }

    /**
     * Gets the semester.
     *
     * @return 1 or 2
     */
    public int getSemester(){
        return semester;
    }

    /**
     * Describes the enrollment, for example "LM121 Y1S1 25/26 (repeat)".
     *
     * @return the course code, year, semester and academic year
     */
    @Override
    public String toString(){
        return course.getCode() + " Y" + yearOfStudy + "S" + semester + " " + academicYear + (repeat ? " (repeat)" : "");      
    }
}
