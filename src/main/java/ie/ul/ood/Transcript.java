package ie.ul.ood;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * A student's academic record: every enrollment with its results, QCA and
 * progression decision, in time order. QCA is calculated by
 * {@link QcaCalculator} and the award classification comes from {@link Course}.
 */
public class Transcript {

    private final Student student;
    private final List<Enrollment> enrollments;
    private final LocalDate dateGenerated;
    private final QcaCalculator calculator;

    /**
     * Creates a transcript. The list is copied, so later changes to it do not
     * affect the transcript. An empty list is allowed for a new student.
     *
     * @param student the student the transcript belongs to
     * @param enrollments the student's enrollments, in any order
     * @param dateGenerated the date the transcript was produced
     * @param calculator the calculator used for QCA
     * @throws IllegalArgumentException if any argument is null, the list contains
     *         null or the same enrollment twice, or an enrollment belongs to a
     *         different student
     */
    public Transcript(Student student, List<Enrollment> enrollments, LocalDate dateGenerated, QcaCalculator calculator){
        if(student == null){
            throw new IllegalArgumentException("A transcript must belong to a student");
        }
        if(enrollments == null){
            throw new IllegalArgumentException("Enrollments list cannot be null");
        }
        if(dateGenerated == null){
            throw new IllegalArgumentException("A transcript must have a generation date");
        }
        if(calculator == null){
            throw new IllegalArgumentException("A transcript needs a QCA calculator");
        }
        List<Enrollment> checked = new ArrayList<>();
        for(Enrollment enrollment : enrollments){
            if(enrollment == null){
                throw new IllegalArgumentException("Enrollments list cannot contain null");
            }
            if(enrollment.getStudent() != student){
                throw new IllegalArgumentException("Enrollment belongs to a different student: " + enrollment);
            }
            for(Enrollment existing : checked){
                if(existing == enrollment){
                    throw new IllegalArgumentException("Enrollment appears twice: " + enrollment);
                }
            }
            checked.add(enrollment);
        }
        this.student = student;
        this.enrollments = List.copyOf(checked);
        this.dateGenerated = dateGenerated;
        this.calculator = calculator;
    }

    /**
     * Gets the enrollments in time order: by academic year, then by semester.
     *
     * @return an unmodifiable list of the enrollments, oldest first
     */
    public List<Enrollment> enrollmentsByPeriod(){
        List<Enrollment> sorted = new ArrayList<>(enrollments);
        sorted.sort(Comparator.comparing(Enrollment::getAcademicYear).thenComparingInt(Enrollment::getSemester));
        return List.copyOf(sorted);
    }

    /**
     * Calculates the QCA for one study period on this transcript, rounded to
     * two decimal places.
     *
     * @param record the enrollment to calculate for
     * @return the semester QCA, or empty if the period has no results that count
     *         toward QCA
     * @throws IllegalArgumentException if the enrollment is null or is not on this
     *         transcript
     */
    public OptionalDouble semesterQca(Enrollment record){
        if(record == null){
            throw new IllegalArgumentException("Record is null, cannot calculate semester QCA");
        }
        if(!enrollments.contains(record)){
            throw new IllegalArgumentException("Enrollment is not part of this transcript: " + record);
        }
        if(!hasEligibleResults(List.of(record))){
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(roundToTwoPlaces(calculator.semesterQca(record)));
    }

    /**
     * Calculates the cumulative QCA across every enrollment, rounded to two
     * decimal places.
     *
     * @return the overall QCA, or empty if there are no results that count
     *         toward QCA
     */
    public OptionalDouble overallQca(){
        if(!hasEligibleResults(enrollments)){
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(roundToTwoPlaces(calculator.overallQca(enrollments)));
    }

    /**
     * Gives the award classification for the overall QCA so far, using the
     * course of the most recent enrollment.
     *
     * @return the classification, or "No award yet" if there is no QCA yet
     */
    public String awardClassification(){
        OptionalDouble qca = overallQca();
        if(qca.isEmpty()){
            return "No award yet";
        }
        List<Enrollment> ordered = enrollmentsByPeriod();
        Course latestCourse = ordered.get(ordered.size() - 1).getCourse();
        return latestCourse.classifyAward(qca.getAsDouble());
    }

    /**
     * Formats the transcript for the command line: each study period with its
     * results, semester QCA and decision, followed by the overall QCA and award
     * classification.
     *
     * @return the transcript as text
     */
    public String formatForCli(){
        StringBuilder text = new StringBuilder();
        text.append("Transcript generated ").append(dateGenerated).append(System.lineSeparator());
        text.append("========================================").append(System.lineSeparator());

        List<Enrollment> ordered = enrollmentsByPeriod();
        if(ordered.isEmpty()){
            text.append("No enrollments yet").append(System.lineSeparator());
        }
        for(Enrollment enrollment : ordered){
            text.append(enrollment).append(System.lineSeparator());
            for(ModuleResult result : enrollment.results()){
                text.append(String.format("  %-8s %s", result.getModule().getCode(), result.getGrade()));
                if(result.getAttemptNumber() > 1){
                    text.append(" (attempt ").append(result.getAttemptNumber()).append(")");
                }
                text.append(System.lineSeparator());
            }
            text.append("  Semester QCA: ").append(formatQca(semesterQca(enrollment))).append(System.lineSeparator());
            text.append("  Decision: ").append(formatDecision(enrollment.getDecision())).append(System.lineSeparator());
            text.append("----------------------------------------").append(System.lineSeparator());
        }

        text.append("Overall QCA: ").append(formatQca(overallQca())).append(System.lineSeparator());
        text.append("Award classification (QCA to date): ").append(awardClassification()).append(System.lineSeparator());
        return text.toString();
    }

    /**
     * Gets the student the transcript belongs to.
     *
     * @return the student
     */
    public Student getStudent(){
        return student;
    }

    /**
     * Gets the date the transcript was produced.
     *
     * @return the generation date
     */
    public LocalDate getDateGenerated(){
        return dateGenerated;
    }

    private boolean hasEligibleResults(List<Enrollment> records){
        for(Enrollment record : records){
            for(ModuleResult result : record.results()){
                if(result.countsTowardQca()){
                    return true;
                }
            }
        }
        return false;
    }

    private double roundToTwoPlaces(double value){
        return Math.round(value * 100) / 100.0;
    }

    private String formatQca(OptionalDouble qca){
        if(qca.isEmpty()){
            return "No QCA yet";
        }
        return String.format("%.2f", qca.getAsDouble());
    }

    private String formatDecision(Optional<ProgressionDecision> decision){
        if(decision.isEmpty()){
            return "Pending";
        }
        return decision.get().getStatus() + " (" + decision.get().getReason() + ")";
    }
}
