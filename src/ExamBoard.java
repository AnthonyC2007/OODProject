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
}