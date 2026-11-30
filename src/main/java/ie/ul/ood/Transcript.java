package ie.ul.ood;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

public class Transcript {

    private final Student student;
    private final List<Enrollment> enrollments;
    private final LocalDate dateGenerated;
    private final QcaCalculator calculator;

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

    public List<Enrollment> enrollmentsByPeriod(){
        List<Enrollment> sorted = new ArrayList<>(enrollments);
        sorted.sort(Comparator.comparing(Enrollment::getAcademicYear).thenComparingInt(Enrollment::getSemester));
        return List.copyOf(sorted);
    }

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

    public OptionalDouble overallQca(){
        if(!hasEligibleResults(enrollments)){
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(roundToTwoPlaces(calculator.overallQca(enrollments)));
    }

    public String awardClassification(){
        OptionalDouble qca = overallQca();
        if(qca.isEmpty()){
            return "No award yet";
        }
        List<Enrollment> ordered = enrollmentsByPeriod();
        Course latestCourse = ordered.get(ordered.size() - 1).getCourse();
        return latestCourse.classifyAward(qca.getAsDouble());
    }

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

    public Student getStudent(){
        return student;
    }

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
