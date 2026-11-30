# University of Limerick — Student Records & Academic Progression System (CS4013)

A robust, modular Java 21 command-line student records and academic progression system designed for the University of Limerick (UL). The system manages programmes, module curricula, student registrations, grade submissions, Quality Credit Average (QCA) calculations, official academic transcripts, and Examination Board progression decisions conforming to the **UL Handbook of Academic Regulations (2026/27)**. All application data is persisted atomically in CSV format without third-party database dependencies.

---

## 👥 Team & Responsibilities

Developed collaboratively by a three-person team for **CS4013 Object-Oriented Design**, with an agreed equal workload division across all project stages:

| Student ID | Name | Core Responsibilities & Assigned Modules |
|---|---|---|
| **25483234** | **Mohammed Hirez** | **User Accounts, Authentication, Role Menus, CLI, CSV Persistence & Academic Adapter**<br>• Classes: `User`, `Student`, `Faculty`, `Department`, `Menu`, `CLI`, `CsvDatabase<T>`, `AcademicAdapter`<br>• Sub-system: User authentication, role-based access control (RBAC), interactive console session handling, thread-safe atomic CSV storage with file-level locking, and service adapter wiring. |
| **25462024** | **Anthony Coughlan** | **Academic Programmes, Curricula, Enrolments, Grades & Transcripts**<br>• Classes: `Course` (abstract), `UndergraduateCourse`, `PostgraduateCourse`, `Module`, `Enrollment`, `ModuleResult`, `Grade` (enum), `Transcript`<br>• Sub-system: Curricula management, module validation, academic period enrolment records, grade point values and honours award classifications. |
| **26396386** | **Arya Gypta** | **QCA Calculations, Progression Rules & Examination Board**<br>• Classes: `QcaCalculator`, `ExamBoard`, `ProgressionRule` (interface), `QcaThresholdRule`, `AllModulesPassedRule`, `CompensationRule`, `ProgressionDecision`, `ProgressionStatus` (enum)<br>• Sub-system: Semester, yearly, and cumulative QCA computation, rule-based progression evaluation, compensation checks for failing grades, and exam board reporting. |

### Contribution Breakdown
As recorded in the agreed team contribution document:
- **Design:** Mohammed (33.3%) \| Anthony (33.3%) \| Arya (33.3%)
- **Documentation:** Mohammed (33.3%) \| Anthony (33.3%) \| Arya (33.3%)
- **Implementation:** Mohammed (33.3%) \| Anthony (33.3%) \| Arya (33.3%)
- **Testing:** Mohammed (33.3%) \| Anthony (33.3%) \| Arya (33.3%)

---

## 🏛️ System Architecture & Object-Oriented Design

The system adheres to modern Object-Oriented principles (encapsulation, abstraction, inheritance, polymorphism, and composition) with loose coupling enabled by interface-driven service contracts:

```
┌─────────────────────────────────────────────────────────────┐
│                    Command-Line Interface                   │
│         CLI  ───►  Menu  ───►  User (Role: Dept/Fac/Stud)   │
└──────────────────────────────┬──────────────────────────────┘
                               │ delegates via
                               ▼
┌─────────────────────────────────────────────────────────────┐
│             Integration Layer (Adapter Pattern)             │
│   CLI.AcademicServices  ◄──  AcademicAdapter (CSV Wiring)   │
│   (Student.Records, Faculty.Records, Department.Operations) │
└──────────────┬──────────────────────────────┬───────────────┘
               │ operates on                  │ calculates & evaluates
               ▼                              ▼
┌──────────────────────────────┐ ┌────────────────────────────┐
│      Curriculum & Records    │ │      QCA & Exam Board      │
│  Course (UG / PG)            │ │  QcaCalculator             │
│  └── Module (Credits, Year)  │ │  ExamBoard                 │
│  Enrollment (Period, Repeat) │ │  ProgressionRule (Strategy)│
│  └── ModuleResult & Grade    │ │  ├── QcaThresholdRule      │
│  Transcript (CLI Formatter)  │ │  ├── CompensationRule      │
│                              │ │  └── AllModulesPassedRule  │
└──────────────┬───────────────┘ └────────────┬───────────────┘
               │                              │
               └──────────────┬───────────────┘
                              ▼
┌─────────────────────────────────────────────────────────────┐
│              Persistence Layer (Repository Pattern)         │
│          CsvDatabase<T>  (Atomic Writes, File Locking)      │
│   accounts.csv │ courses.csv │ modules.csv │ enrollments │… │
└─────────────────────────────────────────────────────────────┘
```

### Applied Design Patterns
1. **Adapter Pattern (`AcademicAdapter`):** Decouples the presentation and menu subsystem from the internal domain models. Implements `CLI.AcademicServices` (comprising `Student.Records`, `Faculty.Records`, and `Department.Operations`), assembling domain aggregates from CSV records on demand.
2. **Strategy / Rule Pattern (`ProgressionRule`):** Enables dynamic, extensible progression evaluation. Concrete rules (`QcaThresholdRule`, `CompensationRule`, `AllModulesPassedRule`) independently evaluate an `Enrollment` and return an immutable `ProgressionDecision`.
3. **Template Method / Inheritance (`Course`):** Abstract `Course` encapsulates shared programme attributes, module mappings, student enrolments, honours classification, and progression orchestration. Subclasses `UndergraduateCourse` and `PostgraduateCourse` register level-specific progression rule pipelines.
4. **Role-Based Access Control (RBAC):** `User` base class specialized into `Department`, `Faculty`, and `Student`. Each role constructs its own contextual menu and restricts commands to authorised operations.
5. **Generic Repository Pattern (`CsvDatabase<T>`):** Type-safe file persistence supporting arbitrary record types via functional `RowCodec<T>`, atomic file replacement, process locking, and schema validation.

---

## 📜 Regulations Implemented & Academic Assumptions

The application models the rules defined in the **UL Handbook of Academic Regulations (2026/27)**:

### 1. Grading Scale (§1.5.1 & §2.4)
Each grade carries a quality point multiplier per credit:
| Grade | Quality Points | Description | Status | Compensatable? |
|---|---|---|---|---|
| **A1** | 4.00 | Excellent | Pass | No |
| **A2** | 3.60 | Very Good | Pass | No |
| **B1** | 3.20 | Good | Pass | No |
| **B2** | 3.00 | Good | Pass | No |
| **B3** | 2.80 | Above Average | Pass | No |
| **C1** | 2.60 | Average | Pass | No |
| **C2** | 2.40 | Below Average | Pass | No |
| **C3** | 2.00 | Bare Pass | Pass | No |
| **D1** | 1.60 | Marginal Fail | Fail | **Yes** (Subject to QCA threshold) |
| **F** | 0.00 | Fail | Fail | No |
| **NG** | 0.00 | No Grade (Absent / Unsubmitted) | Fail | No |

### 2. Quality Credit Average (QCA) (§1.5.2)
- **Calculation:** $\text{QCA} = \frac{\sum (\text{Grade Points} \times \text{Module Credits})}{\sum \text{Module Credits}}$, rounded to 2 decimal places.
- **Scope:** Computed for individual study periods (Semester QCA), academic years (Year QCA), and all completed study periods to date (Cumulative QCA).
- **Default Minimum Progression QCA:** **2.00** (§1.5.3).

### 3. Progression Decisions (§2.5)
The Examination Board reviews student records at the end of each academic semester and applies programme-specific progression rules:
- **Undergraduate Programmes:**
  - Evaluated against `QcaThresholdRule` (cumulative QCA to date $\ge 2.00$) and `CompensationRule`.
  - A marginal fail (`D1`) can be compensated to `PROGRESSING_WITH_COMPENSATION` if the semester QCA meets or exceeds the course minimum (2.00).
  - Failing grades that cannot be compensated (`F`, `NG`, or `D1` with low QCA) result in `REPEAT_MODULES` or `REPEAT_YEAR`.
- **Postgraduate Programmes:**
  - Evaluated against `QcaThresholdRule` (cumulative QCA $\ge 2.00$) and `AllModulesPassedRule`.
  - In accordance with taught postgraduate regulations, **compensation does not apply**. Any grade below C3 triggers a requirement to `REPEAT_MODULES`.
- **Progression Statuses:** `PENDING`, `PROGRESSING`, `PROGRESSING_WITH_COMPENSATION`, `REPEAT_MODULES`, `REPEAT_YEAR`, `ENROLLMENT_TERMINATED`.

### 4. Honours Award Classification (§2.6.2 & §2.7.5)
Both undergraduate degrees and taught master's degrees adhere to the standard UL honours bands based on cumulative QCA:
| Cumulative QCA Band | Award Classification |
|---|---|
| **3.40 – 4.00** | First Class Honours (1.1) |
| **3.00 – 3.39** | Second Class Honours Grade 1 (2.1) |
| **2.60 – 2.99** | Second Class Honours Grade 2 (2.2) |
| **2.00 – 2.59** | Third Class Honours |
| **< 2.00** | No Award Given |

### 5. Multi-Period & Repeat Tracking
- Students enrolling in the same year of study and semester more than once are recorded as a repeat period (`repeat = true`).
- Repeated module attempts are tracked with an attempt index (`attempt = 2`), allowing historic audits and progression oversight.

---

## 📂 Project Structure

```
.
├── src/main/java/ie/ul/ood/       # Production Java source files & test suites
│   ├── User.java                  # Abstract base user (ID, name, login, role, password)
│   ├── Student.java               # Student user & contextual role actions
│   ├── Faculty.java               # Faculty user & grade submission actions
│   ├── Department.java            # Department admin user & curriculum/board actions
│   ├── Menu.java                  # Dynamic interactive console menu engine
│   ├── CLI.java                   # Application entry point, session & login loop
│   ├── CsvDatabase.java           # Generic thread-safe CSV persistence engine
│   ├── AcademicAdapter.java       # Adapter connecting CLI to domain & CSV models
│   ├── Course.java                # Abstract programme model (curriculum & progression)
│   ├── UndergraduateCourse.java   # UG programme with compensation rules
│   ├── PostgraduateCourse.java    # PG programme with all-pass rules
│   ├── Module.java                # Module definition (code, name, credits, teacher)
│   ├── Grade.java                 # UL grading scale enum & point calculations
│   ├── ModuleResult.java          # Student grade entry with attempt counter
│   ├── Enrollment.java            # Student registration for academic study period
│   ├── Transcript.java            # Official formatted student academic transcript
│   ├── QcaCalculator.java         # Semester, year, and cumulative QCA calculator
│   ├── ExamBoard.java             # Examination Board review & report generator
│   ├── ProgressionRule.java       # Interface for progression strategy rules
│   ├── QcaThresholdRule.java      # Enforces cumulative QCA threshold (≥ 2.00)
│   ├── CompensationRule.java      # Evaluates compensatable D1 grades for UG
│   ├── AllModulesPassedRule.java  # Enforces 100% pass rate for PG
│   ├── ProgressionDecision.java   # Immutable progression outcome with rationale
│   ├── ProgressionStatus.java     # Enum of official progression statuses
│   └── *Test.java                 # Unit and integration test suites
├── data/                          # CSV storage directory (accounts, courses, etc.)
│   └── demo-accounts.csv          # Sample seed data for testing
├── docs/                          # Project documentation
│   ├── accounts-cli-csv.md        # Technical CLI and storage architecture guide
│   └── ai-logs/                   # Declarations and AI interaction logs
└── screenshots/                   # Verification run snapshots & test outputs
```

---

## 💾 CSV Data Persistence & Schemas

All entities are saved in plain-text CSV format within the same directory as the accounts file, utilizing atomic file replacements (`.tmp`) and lock files (`.lock`) to prevent file corruption:

1. **`accounts.csv`**
   `user_id,name,login,role,password,department_code`
2. **`courses.csv`**
   `course_code,name,level,duration_years,department_code`
3. **`modules.csv`**
   `course_code,module_code,name,credits,year_of_study,semester,faculty_id`
4. **`enrollments.csv`**
   `student_id,course_code,academic_year,year_of_study,semester,repeat,decision,reason`
5. **`results.csv`**
   `student_id,academic_year,semester,module_code,grade,attempt,faculty_id`

---

## 🚀 Quickstart & How to Run

### Prerequisites
- Java Development Kit (**JDK 21** or later).

### 1. Compilation
From the repository root, compile all source files into the `build/classes` directory:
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

### 2. Initializing Accounts
Before the interactive CLI can start, provision at least one Department administrator account:
```sh
java -cp build/classes ie.ul.ood.CLI --add-department data/demo-accounts.csv
```
*Prompts: Department code (e.g. `CSIS`), Name, User ID, Login username, and Initial password (min 8 chars).*

Provision a Faculty lecturer account:
```sh
java -cp build/classes ie.ul.ood.CLI --add-faculty data/demo-accounts.csv
```
*Prompts: Department code (`CSIS`), Name, User ID (e.g. `fac01`), Login username (`jsmith`), and Initial password.*

### 3. Launching the System
Launch the interactive command-line application:
```sh
java -cp build/classes ie.ul.ood.CLI data/demo-accounts.csv
```
- Sign in using your registered username and password.
- Type `0` to log out of a session.
- Type `q` to quit the menu or `:quit` at the login prompt to exit the program.

---

## 🖥️ End-to-End Walkthrough Demonstration

To demonstrate the full lifecycle of an academic period across all three user roles:

### Step 1: Department Administrator Setup
1. Log in with the **Department** account.
2. Select **`1. Add a student account`**:
   - ID: `25483234`, Name: `Mohammed Hirez`, Login: `mhirez`, Password: `password123`.
3. Select **`2. Add a course`**:
   - Code: `LM121`, Name: `Computer Systems`, Level: `UG`, Duration: `4`.
4. Select **`3. Add a module to a course`**:
   - Course: `LM121`, Module: `CS4013`, Name: `Object-Oriented Development`, Credits: `6`, Year: `1`, Semester: `1`, Faculty ID: `fac01`.
5. Select **`4. Register a student for a study period`**:
   - Student ID: `25483234`, Course: `LM121`, Academic Year: `2026/27`, Year of Study: `1`, Semester: `1`.
6. Select **`0. Log out`**.

### Step 2: Faculty Grade Submission
1. Log in with the **Faculty** account (`jsmith`).
2. Select **`1. List my assigned modules`** $\rightarrow$ verifies `CS4013` is listed.
3. Select **`2. Submit a module result`**:
   - Student ID: `25483234`, Academic Year: `2026/27`, Semester: `1`, Module: `CS4013`, Grade: `A1`.
4. Select **`3. View a student transcript`** $\rightarrow$ shows the student's provisional results.
5. Select **`0. Log out`**.

### Step 3: Convening the Examination Board
1. Log in with the **Department** account.
2. Select **`5. Run an exam board`**:
   - Course: `LM121`, Academic Year: `2026/27`, Semester: `1`.
3. The board automatically checks result completeness, evaluates progression rules, records decisions into `enrollments.csv`, and outputs an audit report:
   ```text
   Exam board: LM121 2026/27 semester 1
   LM121 Y1S1 2026/27 -> PROGRESSING: Cumulative QCA 4.0 meets the minimum of 2.0
   ```
4. Select **`0. Log out`**.

### Step 4: Student Transcript & QCA Review
1. Log in with the **Student** account (`mhirez`).
2. Select **`1. View my transcript`**:
   ```text
   Transcript generated 2026-11-30
   LM121 Y1S1 2026/27
     CS4013   A1
     Semester QCA: 4.00
     Decision: PROGRESSING (Cumulative QCA 4.0 meets the minimum of 2.0)
   ----------------------------------------
   Overall QCA: 4.00
   Award classification (QCA to date): First class honours (1.1)
   ```
3. Select **`2. View current semester QCA`** $\rightarrow$ displays `QCA 4.00`.
4. Select **`3. View cumulative QCA`** $\rightarrow$ displays `QCA 4.00`.
5. Select **`0. Log out`**, then enter **`:quit`** to exit.

---

## 🧪 Verification & Test Suites

The codebase includes comprehensive unit and integration test suites covering domain rules, edge cases, and boundary constraints. Run the test classes using Java:

```sh
# Run all test suites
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

### Test Coverage Highlights
- **`GradeTest`:** Validates quality points, pass/fail thresholds, compensatability flags, and case-insensitive string parsing (`fromText`).
- **`ModuleTest`:** Tests credit constraints (1–30), semester boundaries (1 or 2), mandatory teacher assignment, and non-empty name validations.
- **`ModuleResultTest`:** Validates attempt counting (1 or 2), faculty authorization checks, and point computations.
- **`EnrollmentTest`:** Verifies curriculum membership, prevention of duplicate module results, unmodifiable result collections, and result-locking post exam board decision.
- **`CourseTest`:** Validates curriculum year/semester bounds, prevents duplicate modules, verifies progression rule pipelines for UG vs. PG, and checks honours classification bands.
- **`TranscriptTest`:** Validates chronological period sorting, period QCA, cumulative QCA, defensive copying of enrollment lists, and formatted CLI output.

---

## 📖 Generating Javadoc Documentation

Generate standard HTML API documentation for all public and protected interfaces:

```sh
javadoc --release 21 -Xdoclint:none -d docs/javadoc src/main/java/ie/ul/ood/*.java
```
Once generated, open `docs/javadoc/index.html` in any web browser.

---

## 📅 Team Meetings Summary

| Date | Type | Duration | Attendance | Key Objectives & Outcomes |
|---|---|---|---|---|
| **2026-11-16** | In person | 2 hours | Mohammed, Anthony, Arya | Reviewed project brief, defined system scope, established Git workflow and communication channels. |
| **2026-11-18** | Online | 2 hours | Mohammed, Anthony, Arya | Researched UL Academic Regulations: grading schemes, QCA formulas, progression rules, and transcript formats. |
| **2026-11-20** | Online | 2 hours | Mohammed, Anthony, Arya | Formulated Class-Responsibility-Collaboration (CRC) cards and partitioned domain responsibilities. |
| **2026-11-22** | Online | 1h 30m | Mohammed, Anthony, Arya | Drafted UML class diagrams: attribute typings, method signatures, inheritance hierarchies, and associations. |
| **2026-11-24** | In person | 2 hours | Mohammed, Anthony, Arya | Finalized UML diagrams and formally partitioned class implementation into three distinct modules. |
| **2026-11-26** | Online | 2 hours | Mohammed, Anthony, Arya | Independent implementation phase: constructed core classes and unit tests on feature branches. |
| **2026-11-28** | Online | 1h 30m | Mohammed, Anthony, Arya | Integration review: consolidated code into `ie.ul.ood` package, refined adapter interfaces, and verified builds. |

---

## 📄 License & Academic Integrity
Developed as coursework for **CS4013 Object-Oriented Design**, University of Limerick. Strictly for educational evaluation purposes.
## Assumptions and Regulations

- **Regulations Source:** Based on the University of Limerick Handbook of Academic Regulations (2026/27).
- **Minimum QCA:** The default minimum cumulative QCA for normal progression is 2.00.
- **Compensation:** Allowed only in undergraduate programmes for `D1` grades where semester QCA is $\ge$ 2.00. Postgraduate programmes require passing grades in all modules.
- **Repeat Tracking:** Registering for the same year and semester more than once marks the enrolment as a repeat. Re-taking a module records the result as attempt 2.
- **Data Persistence:** Academic data is stored in CSV files in the same directory as the accounts file, written atomically to avoid corruption.
