package ie.ul.ood;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.ArrayList;

public abstract class Course {

    private final String code;
    private final String name;
    private final int durationYears;
    private final Department department;
    private final Map<Integer, List<Module>> curriculum = new LinkedHashMap<>();
    private final List<Enrollment> enrollments = new ArrayList<>();
    private final double minimumQca;
    private final List<ProgressionRule> progressionRules = new ArrayList<>();

    protected Course(String code, String name, int durationYears, Department department, double minimumQca) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("A course must have a code");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A course must have a name");
        }
        if (durationYears < 1 || durationYears > 5) {
            throw new IllegalArgumentException("Duration outside of specific range (1 - 5) " + durationYears);
        }
        if (department == null) {
            throw new IllegalArgumentException("Course must belong to a department");
        }
        if (minimumQca < 0 || minimumQca > 4.0) {
            throw new IllegalArgumentException("Minimum QCA is out of bounds (0 - 4) " + minimumQca);
        }
        this.code = code.trim().toUpperCase();
        this.name = name.trim();
        this.durationYears = durationYears;
        this.department = department;
        this.minimumQca = minimumQca;
    }

    public abstract String getLevel();

    public String classifyAward(double qca) {
        if (qca > 4.0 || qca < 0) {
            throw new IllegalArgumentException("QCA is out of bounds (0 - 4) " + qca);
        }
        if (qca >= 3.30) {
            return "First class honours (1.1)";
        } else if (qca >= 2.90) {
            return "Second class honours grade 1 (2.1)";
        } else if (qca >= 2.50) {
            return "Second class honours grade 2 (2.2)";
        } else if (qca >= 2.00) {
            return "Third class honours";
        }
        return "No award given";
    }

    public void addModule(int year, Module module) {
        if (year < 1 || year > durationYears) {
            throw new IllegalArgumentException("Year is invalid (Range is 1 - " + durationYears + ") " + year);
        }
        if (module == null) {
            throw new IllegalArgumentException("Must have a valid module");
        }
        if (!curriculum.containsKey(year)) {
            curriculum.put(year, new ArrayList<>());
        }
        for (List<Module> modules : curriculum.values()) {
            if (modules.contains(module)) {
                throw new IllegalArgumentException("Module is already in curriculum " + module);
            }
        }
        curriculum.get(year).add(module);
    }

    public List<Module> modulesFor(int year, int semester) {
        if (year < 1 || year > durationYears) {
            throw new IllegalArgumentException("Year is invalid (Range is 1 - " + durationYears + ") " + year);
        }
        if (semester < 1 || semester > 2) {
            throw new IllegalArgumentException("Semester is invalid (Either 1 or 2) " + semester);
        }
        List<Module> yearly = curriculum.getOrDefault(year, List.of());
        ArrayList<Module> modulesPerSemester = new ArrayList<>();
        for (Module module : yearly) {
            if (module.getSemester() == semester) {
                modulesPerSemester.add(module);
            }
        }
        return modulesPerSemester;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getDurationYears() {
        return durationYears;
    }

    public Department getDepartment() {
        return department;
    }

    public double getMinimumQca() {
        return minimumQca;
    }

    public void addEnrollment(Enrollment e) {
        if (e == null) {
            throw new IllegalArgumentException("Cannot add a null enrollment to the course");
        }
        if (e.getCourse() != this) {
            throw new IllegalArgumentException("Enrollment's course does not match this course");
        }
        for (Enrollment enrolled : enrollments) {
            if (e == enrolled) {
                throw new IllegalStateException("Already existing enrollment in this course.");
            }
        }
        enrollments.add(e);
    }

    public List<Enrollment> enrollments() {
        return List.copyOf(enrollments);
    }

    protected void addRule(ProgressionRule rule) {
        if (rule == null) {
            throw new IllegalArgumentException("A rule cannot be null");
        }
        for (ProgressionRule existingRule : progressionRules) {
            if (rule.equals(existingRule)) {
                throw new IllegalStateException("Rule already exists in rules");
            }
        }
        progressionRules.add(rule);
    }

    public ProgressionDecision evaluateProgression(Enrollment record) {
        if (record == null) {
            throw new IllegalArgumentException("Record is null, cannot evaluate progression");
        }
        if (record.getCourse() != this) {
            throw new IllegalArgumentException("Enrollment belongs to a different course");
        }
        if (!record.hasCompleteResults()) {
            throw new IllegalStateException("Not all modules have been graded to allow for progression decision");
        }
        if (progressionRules.isEmpty()) {
            throw new IllegalStateException("No rules to compare to for progression decision");
        }
        ProgressionDecision worstDecision = progressionRules.get(0).evaluate(record);
        for (ProgressionRule rule : progressionRules) {
            ProgressionDecision loopDecision = rule.evaluate(record);
            int verdict = loopDecision.getStatus().compareTo(worstDecision.getStatus());
            if (verdict > 0) {
                worstDecision = loopDecision;
            }
        }
        return worstDecision;
    }

}
