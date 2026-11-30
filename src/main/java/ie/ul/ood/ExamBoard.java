package ie.ul.ood;

import java.util.ArrayList;
import java.util.List;

/**
 * ExamBoard reviews students in a course for one semester and decides their
 * progression
 */
public class ExamBoard {
    private Course course;
    private String year;
    private int semester;
    private QcaCalculator calculator;

    /**
     * constructor for ExamBoard. checks parameters are valid
     * 
     * @param course     the course being reviewed
     * @param year       the academic year
     * @param semester   the semester
     * @param calculator calculates QCA
     */
    public ExamBoard(Course course, String year, int semester, QcaCalculator calculator) {
        if (course == null) {
            throw new IllegalArgumentException("Missing course");
        }
        if (year == null || year.isBlank()) {
            throw new IllegalArgumentException("Missing academic year");
        }
        if (semester < 1 || semester > 2) {
            throw new IllegalArgumentException("Semester must be 1 or 2: " + semester);
        }
        if (calculator == null) {
            throw new IllegalArgumentException("Missing QCA calculator");
        }
        this.course = course;
        this.year = year;
        this.semester = semester;
        this.calculator = calculator;
    }

    /**
     * gets the enrollments for this year and semester
     * 
     * @return list of enrollments
     */
    public List<Enrollment> gatherEnrollments() {
        List<Enrollment> list = new ArrayList<>();
        for (Enrollment e : course.enrollments()) {
            // only keeping the ones from this year and semester
            if (e.getAcademicYear().equals(year) && e.getSemester() == semester) {
                list.add(e);
            }
        }
        return list;
    }

    /**
     * checks if all results are in
     * 
     * @return true if all results are in
     */
    public boolean resultsComplete() {
        for (Enrollment e : gatherEnrollments()) {
            if (!e.hasCompleteResults()) {
                return false;
            }
        }
        return true;
    }

        /**
     * decides and records each student's progression
     */
    public void evaluateStudents(){
        if(!resultsComplete()){
            throw new IllegalStateException("Not all results are in");
        }
        for(Enrollment e : gatherEnrollments()){
            e.recordDecision(course.evaluateProgression(e));
        }
    }

    /**
     * finds students with QCA below the course minimum
     * @return list of students below the minimum
     */
    public List<Student> studentsBelowMin(){
        List<Student> below = new ArrayList<>();
        for(Enrollment e : gatherEnrollments()){
            if(calculator.semesterQca(e) < course.getMinimumQca()){
                below.add(e.getStudent());
            }
        }
        return below;
    }

    /**
     * replaces a student's decision
     * @param e the student's enrollment
     * @param decision the new decision
     */
    public void overrideDecision(Enrollment e, ProgressionDecision decision){
        if(e == null || decision == null){
            throw new IllegalArgumentException("Missing enrollment or decision");
        }
        //recording again replaces the old decision
        e.recordDecision(decision);
    }

    /**
     * produces a string report of the board's decisions
     * @return the report
     */
    public String generateReport(){
        String report = "Exam board: "+course.getCode()+" "+year+" semester "+semester+"\n";
        for(Enrollment e : gatherEnrollments()){
            if(e.getDecision().isPresent()){
                ProgressionDecision d = e.getDecision().get();
                report += e.getStudent().userId() + " (" + e + ") -> " + d.getStatus() + ": " + d.getReason() + "\n";
            } else {
                report += e.getStudent().userId() + " (" + e + ") -> no decision yet\n";
            }
        }
        return report;
    }
}