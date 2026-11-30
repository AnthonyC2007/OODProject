package ie.ul.ood;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.ArrayList;

/**
 * A programme of study run by a department. A course holds its curriculum
 * (the modules taught in each year), the students enrolled on it and the
 * progression rules used to decide whether they move on.
 * <p>
 * Subclasses give the course level. Award classification and progression
 * evaluation are shared, because UL uses the same honours bands for
 * undergraduate and taught master's degrees (Handbook 2026/27, sections
 * 2.6.2 and 2.7.5), and courses differ only in which rules they apply.
 */
public abstract class Course {

    private final String code;
    private final String name;
    private final int durationYears;
    private final Department department;
    private final Map<Integer, List<Module>> curriculum = new LinkedHashMap<>();
    private final List<Enrollment> enrollments = new ArrayList<>();
    private final double minimumQca;
    private final List<ProgressionRule> progressionRules = new ArrayList<>();

    /**
     * Creates a course with an empty curriculum. The code is stored in upper
     * case and the code and name are trimmed.
     *
     * @param code the course code, such as "LM121"
     * @param name the course name
     * @param durationYears how many years the course runs, from 1 to 5
     * @param department the department that runs the course
     * @param minimumQca the minimum cumulative QCA needed to progress, from 0 to
     *        4.00 (UL's default is 2.00, Handbook 2026/27 section 1.5.3)
     * @throws IllegalArgumentException if the code or name is null or blank, the
     *         department is null, or the duration or minimum QCA is out of range
     */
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

    /**
     * Gets the level of the course, such as "Undergraduate" or "Postgraduate".
     *
     * @return the course level
     */
    public abstract String getLevel();

    /**
     * Gives the award classification for a final cumulative QCA, using the
     * honours bands in the Handbook 2026/27 (sections 2.6.2 and 2.7.5).
     *
     * @param qca the cumulative QCA, from 0 to 4.00
     * @return the classification, or "No award given" below 2.00
     * @throws IllegalArgumentException if the QCA is below 0 or above 4.00
     */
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

    /**
     * Adds a module to the curriculum for one year of the course. A module can
     * appear only once in the whole curriculum.
     *
     * @param year the year of the course, from 1 to the course's duration
     * @param module the module to add
     * @throws IllegalArgumentException if the year is out of range, the module is
     *         null, or the module is already in the curriculum
     */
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

    /**
     * Gets the modules taught in one year and semester of the course.
     *
     * @param year the year of the course, from 1 to the course's duration
     * @param semester the semester, 1 or 2
     * @return a new list of the matching modules, empty if there are none
     * @throws IllegalArgumentException if the year or semester is out of range
     */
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

    /**
     * Gets the course code.
     *
     * @return the code in upper case
     */
    public String getCode() {
        return code;
    }

    /**
     * Gets the course name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets how many years the course runs.
     *
     * @return the duration in years
     */
    public int getDurationYears() {
        return durationYears;
    }

    /**
     * Gets the department that runs the course.
     *
     * @return the department
     */
    public Department getDepartment() {
        return department;
    }

    /**
     * Gets the minimum cumulative QCA needed to progress on this course.
     *
     * @return the minimum QCA
     */
    public double getMinimumQca() {
        return minimumQca;
    }

    /**
     * Adds a student's enrollment to this course.
     *
     * @param e the enrollment to add
     * @throws IllegalArgumentException if the enrollment is null or belongs to a
     *         different course
     * @throws IllegalStateException if the enrollment has already been added
     */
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

    /**
     * Gets the enrollments on this course.
     *
     * @return an unmodifiable copy of the enrollments
     */
    public List<Enrollment> enrollments() {
        return List.copyOf(enrollments);
    }

    /**
     * Adds a progression rule that this course applies when evaluating
     * students. Subclasses call this to choose their rules.
     *
     * @param rule the rule to add
     * @throws IllegalArgumentException if the rule is null
     * @throws IllegalStateException if the same rule has already been added
     */
    protected final void addRule(ProgressionRule rule) {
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

    /**
     * Evaluates an enrollment against every progression rule of this course
     * and returns the most severe decision. The decision is not recorded on
     * the enrollment; the exam board reviews it and records it.
     *
     * @param record the enrollment to evaluate
     * @return the most severe decision any rule reached
     * @throws IllegalArgumentException if the enrollment is null or belongs to a
     *         different course
     * @throws IllegalStateException if any module is still missing a result, or
     *         the course has no progression rules
     */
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
