# UL Student Records System (CS4013)

Java command-line student records and progression management system built for the University of Limerick (CS4013 Object-Oriented Design).

The system allows university departments to set up degree programmes and modules, faculty members to submit student grades, students to view their transcripts and QCA, and exam boards to evaluate student progression decisions based on UL academic regulations. All records are stored locally in CSV files.

## Team and Workload Split

The implementation was split equally among the three team members based on our agreed UML design:

- **Mohammed Hirez (25483234)** — Users, CLI, and CSV Persistence
  - Built user authentication, role-based menus (Department, Faculty, Student), command routing, the atomic CSV database engine, and the academic adapter connecting the CLI to the domain model.
  - Classes: `User`, `Student`, `Faculty`, `Department`, `Menu`, `CLI`, `CsvDatabase<T>`, `AcademicAdapter`.

- **Anthony Coughlan (25462024)** — Courses, Grades, and Transcripts
  - Built course structures (Undergraduate and Postgraduate), module definitions, student enrolment records, grade points and validation, and formatted transcript generation.
  - Classes: `Course`, `UndergraduateCourse`, `PostgraduateCourse`, `Module`, `Enrollment`, `ModuleResult`, `Grade`, `Transcript`.

- **Arya Gypta (26396386)** — QCA, Progression Rules, and Exam Boards
  - Built QCA calculation (semester, yearly, and cumulative), progression evaluation rules, undergraduate compensation logic, and exam board reports and decisions.
  - Classes: `QcaCalculator`, `ExamBoard`, `ProgressionRule`, `QcaThresholdRule`, `AllModulesPassedRule`, `CompensationRule`, `ProgressionDecision`, `ProgressionStatus`.

## Project Layout

- `src/main/java/ie/ul/ood/` — All Java source files and test classes (package `ie.ul.ood`)
- `data/` — CSV data files (`demo-accounts.csv`, `courses.csv`, `modules.csv`, `enrollments.csv`, `results.csv`)
- `docs/` — Documentation, AI logs, and notes (`docs/accounts-cli-csv.md`, `docs/ai-logs/`)
- `screenshots/` — Development and test run screenshots

## How the System Works

The application operates through three distinct user roles:

1. **Department:**
   - Adds student accounts.
   - Creates undergraduate or postgraduate courses.
   - Adds modules to a course curriculum and assigns a faculty teacher.
   - Registers students for a specific study period (year and semester).
   - Convenes and runs the Examination Board once grades are submitted.

2. **Faculty:**
   - Views modules currently assigned to them to teach.
   - Submits grades for registered students on their assigned modules.
   - Views transcripts for students enrolled in their modules.

3. **Student:**
   - Views their official formatted transcript with full history and decisions.
   - Checks their current semester QCA.
   - Checks their cumulative QCA and honours award classification.

4. **Exam Board & Progression Decisions:**
   - Runs at the end of a study period when all results are complete.
   - Evaluates each student using the course's progression rules:
     - Minimum QCA required to progress is 2.00.
     - **Undergraduate:** A student who passes all modules progresses as normal (`PROGRESSING`). If they receive a `D1` grade, it can be compensated if their semester QCA is at least 2.00 (`PROGRESSING_WITH_COMPENSATION`). Non-compensatable fails require `REPEAT_MODULES` or `REPEAT_YEAR`.
     - **Postgraduate:** All modules must be passed (`C3` or higher); compensation does not apply.

## How to Run

### 1. Compile the Project
From the repository root:
```sh
mkdir -p build/classes
javac --release 21 -d build/classes src/main/java/ie/ul/ood/*.java
```

### 2. Set Up Accounts
If starting fresh or adding new demo accounts, provision initial staff accounts:
```sh
# Add a department account (e.g. CSIS)
java -cp build/classes ie.ul.ood.CLI --add-department data/demo-accounts.csv

# Add a faculty member (assigned to that department)
java -cp build/classes ie.ul.ood.CLI --add-faculty data/demo-accounts.csv
```

### 3. Run the CLI
Start the interactive application:
```sh
java -cp build/classes ie.ul.ood.CLI data/demo-accounts.csv
```
- Sign in with your username and password.
- Type `0` to log out of the current role.
- Type `q` to return from a menu, or `:quit` at the login prompt to exit.

## Running Tests

Each subsystem includes a standalone test class with a `main` method to verify functionality:

```sh
java -cp build/classes ie.ul.ood.GradeTest
java -cp build/classes ie.ul.ood.ModuleTest
java -cp build/classes ie.ul.ood.ModuleResultTest
java -cp build/classes ie.ul.ood.EnrollmentTest
java -cp build/classes ie.ul.ood.CourseTest
java -cp build/classes ie.ul.ood.TranscriptTest
```

## Assumptions and Regulations

- **Regulations Source:** Based on the University of Limerick Handbook of Academic Regulations (2026/27).
- **Minimum QCA:** The default minimum cumulative QCA for normal progression is 2.00.
- **Compensation:** Allowed only in undergraduate programmes for `D1` grades where semester QCA is $\ge$ 2.00. Postgraduate programmes require passing grades in all modules.
- **Repeat Tracking:** Registering for the same year and semester more than once marks the enrolment as a repeat. Re-taking a module records the result as attempt 2.
- **Data Persistence:** Academic data is stored in CSV files in the same directory as the accounts file, written atomically to avoid corruption.
