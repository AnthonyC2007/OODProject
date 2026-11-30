# University of Limerick Student Records & Academic Progression System (CS4013)

A Java 21 command-line student records and academic progression system for the University of Limerick (UL). It manages programmes, module curricula, student registrations, grade submissions, Quality Credit Average (QCA) calculations, transcripts and Examination Board progression decisions, following the **UL Handbook of Academic Regulations (2026/27)**. All data is stored in CSV files, with no third-party libraries.

---

## 👥 Team & Responsibilities

Developed by a three-person team for **CS4013 Object-Oriented Design**, with an agreed equal workload split:

| Student ID | Name | Responsibilities | Classes |
|---|---|---|---|
| 25483234 | **Mohammed Hirez** | User accounts, authentication, role menus, CLI, CSV persistence, academic adapter | `User`, `Student`, `Faculty`, `Department`, `Menu`, `CLI`, `CsvDatabase<T>`, `AcademicAdapter` |
| 25462024 | **Anthony Coughlan** | Programmes, curricula, enrolments, grades, transcripts, award classification | `Course` (abstract), `UndergraduateCourse`, `PostgraduateCourse`, `Module`, `Enrollment`, `ModuleResult`, `Grade` (enum), `Transcript` |
| 26396386 | **Arya Gupta** | QCA calculation, progression rules, compensation, exam board | `QcaCalculator`, `ExamBoard`, `ProgressionRule` (interface), `QcaThresholdRule`, `AllModulesPassedRule`, `CompensationRule`, `ProgressionDecision`, `ProgressionStatus` (enum) |

### Contribution Breakdown
As recorded in the team contribution document:
- **Design:** Mohammed 33.3% | Anthony 33.3% | Arya 33.3%
- **Documentation:** Mohammed 33.3% | Anthony 33.3% | Arya 33.3%
- **Implementation:** Mohammed 33.3% | Anthony 33.3% | Arya 33.3%
- **Testing:** Mohammed 33.3% | Anthony 33.3% | Arya 33.3%

---

## 🏛️ System Architecture & Object-Oriented Design

The design uses encapsulation, abstraction, inheritance, polymorphism and composition, with interfaces keeping the layers loosely coupled:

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
1. **Adapter (`AcademicAdapter`):** decouples the menus from the domain model. It implements `CLI.AcademicServices` (`Student.Records`, `Faculty.Records`, `Department.Operations`) and builds domain objects from the CSV records.
2. **Strategy (`ProgressionRule`):** each rule (`QcaThresholdRule`, `CompensationRule`, `AllModulesPassedRule`) evaluates an `Enrollment` independently and returns an immutable `ProgressionDecision`.
3. **Template Method / Inheritance (`Course`):** the abstract `Course` holds shared programme data, curriculum, enrolments, award classification and progression evaluation. `UndergraduateCourse` and `PostgraduateCourse` register their own rules.
4. **Role-based access:** `User` is specialised into `Department`, `Faculty` and `Student`, each with its own menu and allowed actions.
5. **Generic Repository (`CsvDatabase<T>`):** type-safe CSV storage for any record type through a `RowCodec<T>`, with atomic file replacement, file locking and header validation.

---

## 📜 Regulations Implemented

Based on the **UL Handbook of Academic Regulations (2026/27)**.

### 1. Grading Scale (§2.5.2)
| Grade | Quality Points | Pass? | Compensatable? |
|---|---|---|---|
| A1 | 4.00 | Pass | No |
| A2 | 3.60 | Pass | No |
| B1 | 3.20 | Pass | No |
| B2 | 3.00 | Pass | No |
| B3 | 2.80 | Pass | No |
| C1 | 2.60 | Pass | No |
| C2 | 2.40 | Pass | No |
| C3 | 2.00 | Pass | No |
| D1 | 1.60 | Fail | **Yes** (if QCA meets the course minimum) |
| F | 0.00 | Fail | No |
| NG | 0.00 | Fail | No |

### 2. Quality Credit Average (§4.3.1.2)
- **Formula:** QCA = Σ (grade points × module credits) ÷ Σ module credits, rounded to 2 decimal places.
- **Scope:** semester QCA (one study period), year QCA, and cumulative QCA (all study periods to date).
- **Minimum progression QCA:** 2.00 (§1.5.3).

### 3. Progression Decisions (§1.5.3)
The exam board reviews one course for one academic year and semester, once all results are in. Each course runs its own rules and keeps the most severe outcome:
- **Undergraduate:** `QcaThresholdRule` + `CompensationRule`.
  - Cumulative QCA below 2.00 → `REPEAT_YEAR`.
  - Any F or NG → `REPEAT_MODULES`.
  - D1 with semester QCA ≥ 2.00 → `PROGRESSING_WITH_COMPENSATION`; otherwise `REPEAT_MODULES`.
- **Postgraduate:** `QcaThresholdRule` + `AllModulesPassedRule`. Compensation does not apply, so any grade below C3 → `REPEAT_MODULES`.
- **Statuses:** `PENDING`, `PROGRESSING`, `PROGRESSING_WITH_COMPENSATION`, `REPEAT_MODULES`, `REPEAT_YEAR`, `ENROLLMENT_TERMINATED`.

### 4. Honours Award Classification (§2.6.2 & §2.7.5)
Undergraduate degrees and taught master's degrees use the same bands, based on cumulative QCA:

| Cumulative QCA | Award |
|---|---|
| 3.30 – 4.00 | First Class Honours (1.1) |
| 2.90 – 3.29 | Second Class Honours Grade 1 (2.1) |
| 2.50 – 2.89 | Second Class Honours Grade 2 (2.2) |
| 2.00 – 2.49 | Third Class Honours |
| below 2.00 | No award |

### 5. Repeats
- Registering a student for the same year of study and semester again marks the enrolment as a repeat (`repeat = true`).
- A second result for the same module is recorded as attempt 2. Only attempts 1 and 2 are allowed.

---

## 📝 Assumptions

**Grades and QCA**
- D2 is not used. Following the 2026/27 handbook, D1 is the only compensatable grade.
- Pass/fail and administrative grades (P, N, G, I, M) are not modelled, so every module counts toward QCA.
- When no eligible results exist, `QcaCalculator` returns 0.0 rather than an empty value. Progression is only evaluated once all results are in, so 0.0 at that point means genuine fails.
- When a module is repeated, both attempts count toward cumulative QCA.
- Year weighting for cumulative QCA (Note 2 under §4.3.1.2) is not implemented.

**Progression**
- `QcaThresholdRule` uses cumulative QCA across this enrollment and the student's earlier enrollments on the same course, ordered by academic year, then semester.
- `CompensationRule` checks D1 grades against the semester QCA.
- The order of the `ProgressionStatus` values is their severity. `Course.evaluateProgression` keeps the most severe decision from its rules, so changing the enum order changes outcomes.
- `PENDING` and `ENROLLMENT_TERMINATED` exist, but no rule produces them. `ENROLLMENT_TERMINATED` can only be set by an exam board override.
- The handbook allows repeating a full semester, but there is no status for it. The repeat type is given by `REPEAT_MODULES` or `REPEAT_YEAR` and the decision's reason.
- Residual QCA, annual-repeat limits and programme-specific bans on D1 (§3.7) are not implemented.
- Courses created through the CLI use a minimum QCA of 2.00. The rule does not check that a course's minimum is between 0 and 4.

**Exam board**
- One exam board covers one course for one academic year and one semester (1 or 2).
- Decisions are recorded straight onto each enrollment. An override replaces the existing decision.
- `studentsBelowMin` uses semester QCA, so a student with no results counts as below the minimum.

**Data**
- Academic years must use one consistent format (e.g. `2026/27`), because study periods are ordered by comparing the academic year as text.
- Academic data is stored next to the accounts file and written atomically to avoid corruption.

---

## 📂 Project Structure

```
.
├── src/main/java/ie/ul/ood/       # All Java source files and test classes (package ie.ul.ood)
├── data/                          # CSV data with test data for the demo
│   ├── demo-accounts.csv
│   ├── courses.csv
│   ├── modules.csv
│   ├── enrollments.csv
│   └── results.csv
├── docs/                          # Documentation
│   ├── accounts-cli-csv.md        # CLI and storage guide
│   ├── CRC_Cards.docx, UML_Class_Diagram.pdf, CS4013_GenAI_Declaration_Group.docx
└── screenshots/                   # Development and test run screenshots
```

---

## 💾 CSV Data & Schemas

All files sit in the same folder as the accounts file. Writes go to a temporary file (`.tmp`) that replaces the original, with a lock file (`.lock`) to prevent corruption.

| File | Columns |
|---|---|
| `accounts.csv` | `user_id,name,login,role,password,department_code` |
| `courses.csv` | `course_code,name,level,duration_years,department_code` |
| `modules.csv` | `course_code,module_code,name,credits,year_of_study,semester,faculty_id` |
| `enrollments.csv` | `student_id,course_code,academic_year,year_of_study,semester,repeat,decision,reason` |
| `results.csv` | `student_id,academic_year,semester,module_code,grade,attempt,faculty_id` |

---

## 🚀 How to Run

### Prerequisites
- JDK 21 or later.

### 1. Compile
From the repository root:
```sh
mkdir -p build/classes
javac --release 21 -d build/classes src/main/java/ie/ul/ood/*.java
```

### 2. Run with the demo data
```sh
java -cp build/classes ie.ul.ood.CLI data/demo-accounts.csv
```

**Demo logins**

| Role | Login | Password |
|---|---|---|
| Department (CSIS) | `csis` | `csis2026` |
| Faculty | `jsmith` / `tbyrne` | `password123` |
| Student | `amurphy`, `cwalsh`, `nkelly`, `sobrien`, `ebyrne`, `ldoyle`, `snolan` | `password123` |

- Type `0` to log out, `q` to leave a role menu, or `:quit` at the login prompt to exit.

### 3. Starting from empty data (optional)
To create staff accounts yourself:
```sh
java -cp build/classes ie.ul.ood.CLI --add-department data/demo-accounts.csv
java -cp build/classes ie.ul.ood.CLI --add-faculty data/demo-accounts.csv
```
You'll be asked for a department code, name, user ID, login and a password of at least 8 characters.

---

## 🖥️ End-to-End Walkthrough

### Step 1: Department setup
1. Log in as the **Department** account.
2. **1. Add a student account**: ID `25483234`, Name `Mohammed Hirez`, Login `mhirez`, Password `password123`.
3. **2. Add a course**: Code `LM121`, Name `Computer Systems`, Level `UG`, Duration `4`.
4. **3. Add a module to a course**: Course `LM121`, Module `CS4013`, Name `Object-Oriented Development`, Credits `6`, Year `1`, Semester `1`, Faculty ID `fac01`.
5. **4. Register a student for a study period**: Student `25483234`, Course `LM121`, Academic Year `2026/27`, Year of Study `1`, Semester `1`.
6. **0. Log out**.

### Step 2: Faculty grade submission
1. Log in as the **Faculty** account (`jsmith`).
2. **1. List my assigned modules**: `CS4013` is listed.
3. **2. Submit a module result**: Student `25483234`, Academic Year `2026/27`, Semester `1`, Module `CS4013`, Grade `A1`.
4. **3. View a student transcript**: shows the provisional result.
5. **0. Log out**.

### Step 3: Exam board
1. Log in as the **Department** account.
2. **5. Run an exam board**: Course `LM121`, Academic Year `2026/27`, Semester `1`.
3. The board checks every result is in, applies the progression rules, saves the decisions to `enrollments.csv` and prints a report:
   ```text
   Exam board: LM121 2026/27 semester 1
   25483234 (LM121 Y1S1 2026/27) -> PROGRESSING: Cumulative QCA 4.0 meets the minimum of 2.0
   ```
4. **0. Log out**.

### Step 4: Student transcript
1. Log in as the **Student** account (`mhirez`).
2. **1. View my transcript**:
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
3. **2. View current semester QCA** and **3. View cumulative QCA**: both show `QCA 4.00`.
4. **0. Log out**, then `:quit`.

---

## 🧪 Tests

Each test class has a `main` method and prints expected vs actual results. After compiling:

```sh
java -cp build/classes ie.ul.ood.GradeTest
java -cp build/classes ie.ul.ood.ModuleTest
java -cp build/classes ie.ul.ood.ModuleResultTest
java -cp build/classes ie.ul.ood.EnrollmentTest
java -cp build/classes ie.ul.ood.CourseTest
java -cp build/classes ie.ul.ood.TranscriptTest
java -cp build/classes ie.ul.ood.QcaCalculatorTest
java -cp build/classes ie.ul.ood.ProgressionDecisionTest
java -cp build/classes ie.ul.ood.RulesTest
java -cp build/classes ie.ul.ood.ExamBoardTest
```

| Test class | What it checks |
|---|---|
| `GradeTest` | Quality points, pass/fail, compensatable flags, case-insensitive `fromText` |
| `ModuleTest` | Credit limits (1–30), semester (1 or 2), required teacher, non-empty names |
| `ModuleResultTest` | Attempt numbers (1 or 2), faculty checks, point calculation |
| `EnrollmentTest` | Curriculum membership, no duplicate results, unmodifiable result lists, results locked after a decision |
| `CourseTest` | Curriculum bounds, no duplicate modules, UG vs PG rule pipelines, award bands |
| `TranscriptTest` | Period ordering, period and cumulative QCA, defensive copies, CLI output |
| `QcaCalculatorTest` | Semester, year and overall QCA against hand-calculated values; no results and empty lists return 0.0 |
| `ProgressionDecisionTest` | Getters, and rejection of a null status or blank reason |
| `RulesTest` | Each rule's outcome: passing, low QCA, D1 with high and low QCA, F, null calculator |
| `ExamBoardTest` | Invalid semester, gathering enrollments, refusing to run with incomplete results, students below minimum, report, override |

---

## 📖 Javadoc

```sh
javadoc --release 21 -Xdoclint:none -d docs/javadoc src/main/java/ie/ul/ood/*.java
```
Then open `docs/javadoc/index.html` in a browser.

---

## 📅 Team Meetings

| Date | Type | Duration | Attendance | Outcomes |
|---|---|---|---|---|
| 2026-11-16 | In person | 2 hours | Mohammed, Anthony, Arya | Reviewed the brief, defined scope, set up the Git workflow and communication channels. |
| 2026-11-18 | Online | 2 hours | Mohammed, Anthony, Arya | Researched UL regulations: grading, QCA, progression rules, transcript format. |
| 2026-11-20 | Online | 2 hours | Mohammed, Anthony, Arya | Wrote CRC cards and divided responsibilities. |
| 2026-11-22 | Online | 1h 30m | Mohammed, Anthony, Arya | Drafted the UML class diagram: attributes, methods, inheritance and associations. |
| 2026-11-24 | In person | 2 hours | Mohammed, Anthony, Arya | Finalised the UML and split class implementation into three parts. |
| 2026-11-26 | Online | 2 hours | Mohammed, Anthony, Arya | Implementation: core classes and tests on feature branches. |
| 2026-11-28 | Online | 1h 30m | Mohammed, Anthony, Arya | Integration: merged code into the `ie.ul.ood` package, refined adapter interfaces, verified builds. |

---

## 📄 Academic Integrity
Developed as coursework for **CS4013 Object-Oriented Design**, University of Limerick. AI usage is declared in `docs/Group_Gen_AI_Log.docx`.
