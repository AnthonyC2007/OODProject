package ie.ul.ood;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TranscriptTest {

    public static void main(String[] args){
        Course lm121 = new UndergraduateCourse("LM121", "Computer Science", 4, new Department("D001", "Computer Science", "csdept", "password123", "CS", null, null), 2.00);
        Module cs4096 = new Module("CS4096", "AI for games", 6, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        Module cs4122 = new Module("CS4122", "Calculus 1", 6, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        Module cs4013 = new Module("CS4013", "Object Oriented Development", 6, 2, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        Module cs4141 = new Module("CS4141", "Intro to Programming", 6, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null));
        lm121.addModule(1, cs4096);
        lm121.addModule(1, cs4122);
        lm121.addModule(1, cs4013);
        lm121.addModule(2, cs4141);

        Student student = new Student("S001", "Test Student", "student", "password123", null);
        QcaCalculator calculator = new QcaCalculator();
        LocalDate date = LocalDate.of(2026, 11, 30);

        // Y1S1: A1 + B2 -> (4.00*6 + 3.00*6) / 12 = 3.50, complete, decision recorded
        Enrollment y1s1 = new Enrollment(student, lm121, "25/26", 1, 1, false);
        y1s1.addResult(new ModuleResult(cs4096, Grade.A1, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null)));
        y1s1.addResult(new ModuleResult(cs4122, Grade.B2, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null)));
        y1s1.recordDecision(new ProgressionDecision(ProgressionStatus.PROGRESSING, "All modules passed"));

        // Y1S2: C1 -> 2.60, no decision yet
        Enrollment y1s2 = new Enrollment(student, lm121, "25/26", 1, 2, false);
        y1s2.addResult(new ModuleResult(cs4013, Grade.C1, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null)));

        // Y2S1: B1 on a second attempt -> 3.20
        Enrollment y2s1 = new Enrollment(student, lm121, "26/27", 2, 1, false);
        y2s1.addResult(new ModuleResult(cs4141, Grade.B1, 2, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null)));

        // deliberately out of order
        List<Enrollment> outOfOrder = new ArrayList<>();
        outOfOrder.add(y2s1);
        outOfOrder.add(y1s2);
        outOfOrder.add(y1s1);
        Transcript transcript = new Transcript(student, outOfOrder, date, calculator);

        System.out.println("by period (expect 25/26 S1, 25/26 S2, 26/27 S1): " + transcript.enrollmentsByPeriod());
        System.out.println("Y1S1 QCA (expect 3.5): " + transcript.semesterQca(y1s1));
        System.out.println("Y1S2 QCA (expect 2.6): " + transcript.semesterQca(y1s2));
        System.out.println("overall QCA (expect 3.2): " + transcript.overallQca());
        System.out.println("award (expect 2.1): " + transcript.awardClassification());

        outOfOrder.clear();
        System.out.println("after clearing caller's list (expect 3): " + transcript.enrollmentsByPeriod().size());
        try{
            transcript.enrollmentsByPeriod().add(y1s1);
        }catch(UnsupportedOperationException e){
            System.out.println("add to returned list (expect blocked): blocked");
        }

        Transcript empty = new Transcript(student, List.of(), date, calculator);
        System.out.println("empty overall QCA (expect OptionalDouble.empty): " + empty.overallQca());
        System.out.println("empty award (expect No award yet): " + empty.awardClassification());

        Student failingStudent = new Student("S001", "Test Student", "student", "password123", null);
        Enrollment allF = new Enrollment(failingStudent, lm121, "25/26", 1, 2, false);
        allF.addResult(new ModuleResult(cs4013, Grade.F, 1, new Faculty("F001", "Test Lecturer", "lecturer", "password123", "CS", null)));
        Transcript failing = new Transcript(failingStudent, List.of(allF), date, calculator);
        System.out.println("all F QCA (expect 0.0, not empty): " + failing.overallQca());
        System.out.println("all F award (expect No award given): " + failing.awardClassification());

        Enrollment noResults = new Enrollment(student, lm121, "26/27", 2, 2, false);
        Transcript pending = new Transcript(student, List.of(noResults), date, calculator);
        System.out.println("period with no results (expect empty): " + pending.semesterQca(noResults));

        try{
            new Transcript(null, List.of(), date, calculator);
        }catch(IllegalArgumentException e){
            System.out.println("null student (expect error): " + e.getMessage());
        }
        try{
            new Transcript(student, null, date, calculator);
        }catch(IllegalArgumentException e){
            System.out.println("null list (expect error): " + e.getMessage());
        }
        try{
            new Transcript(student, List.of(), null, calculator);
        }catch(IllegalArgumentException e){
            System.out.println("null date (expect error): " + e.getMessage());
        }
        try{
            new Transcript(student, List.of(), date, null);
        }catch(IllegalArgumentException e){
            System.out.println("null calculator (expect error): " + e.getMessage());
        }
        try{
            List<Enrollment> withNull = new ArrayList<>();
            withNull.add(y1s1);
            withNull.add(null);
            new Transcript(student, withNull, date, calculator);
        }catch(IllegalArgumentException e){
            System.out.println("null inside list (expect error): " + e.getMessage());
        }
        try{
            new Transcript(student, List.of(y1s1, allF), date, calculator);
        }catch(IllegalArgumentException e){
            System.out.println("another student's enrollment (expect error): " + e.getMessage());
        }
        try{
            new Transcript(student, List.of(y1s1, y1s1), date, calculator);
        }catch(IllegalArgumentException e){
            System.out.println("same enrollment twice (expect error): " + e.getMessage());
        }
        try{
            transcript.semesterQca(noResults);
        }catch(IllegalArgumentException e){
            System.out.println("QCA for enrollment not on transcript (expect error): " + e.getMessage());
        }
        try{
            transcript.semesterQca(null);
        }catch(IllegalArgumentException e){
            System.out.println("QCA for null (expect error): " + e.getMessage());
        }

        System.out.println();
        System.out.println(transcript.formatForCli());
        System.out.println(empty.formatForCli());
    }
}
