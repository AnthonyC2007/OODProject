# CS4013 Generative AI Declaration (Group)

Team: Anthony Coughlan, Mohammed Hirez, Arya Gupta. Part A is the group summary; Parts B and C follow for each member.

## Part A: Group Summary

### AI tools used

| Tool | Used by | How |
|---|---|---|
| Claude (Anthropic) | All three members | Anthony: Claude Code with access to the repository. Arya: the Claude app, without repository access. Mohammed: Claude. |
| ChatGPT (OpenAI) | Mohammed | Brainstorming design and test ideas, debugging. |

### Purposes

The team mainly used AI as a tutor and reviewer rather than to write the system.

- **Understanding requirements:** explaining the UL Handbook rules (QCA, minimum standard, compensation, award classification) and Java/OO concepts.
- **Design advice:** an adapter interface so the CLI could be built before the domain classes existed; progression rules behind an interface; a shared `classifyAward` in `Course`; return types, immutability and enum values.
- **Code review and debugging** of code members had already written.
- **Testing:** brainstorming edge cases and boundary values, and reviewing test classes.
- **Limited code generation:** `Transcript`, `TranscriptTest`, one block of `CourseTest`, Javadoc on Anthony's classes, and moving files into the `ie.ul.ood` package.
- **Tooling and documentation:** Git/GitHub help, drafting the CRC cards from the final code, and drafting the individual AI declarations.

### Components influenced

| Level of AI involvement | Components |
|---|---|
| Written by AI, then reviewed by the member | `Transcript`, `TranscriptTest`, the `evaluateProgression` block of `CourseTest`, Javadoc on Anthony's 8 classes, the package move |
| Written by members, with AI explanation, suggestions or review | `Grade`, `Module`, `ModuleResult`, `Enrollment`, `Course`, `UndergraduateCourse`, `PostgraduateCourse`, `User`, `Student`, `Faculty`, `Department`, `Menu`, `CLI`, `CsvDatabase`, `AcademicAdapter`, `QcaCalculator`, `ExamBoard`, `ProgressionRule`, `QcaThresholdRule`, `AllModulesPassedRule`, `CompensationRule`, `ProgressionDecision`, `ProgressionStatus` |
| Design and documentation | The adapter between CLI and domain classes, the progression-rule interface, the CRC cards, the AI usage declarations |

### Verification

- **Checked against the regulations:** rule-based logic was compared with the UL Handbook (§1.5.3, §2.5.2, §2.6.2, §4.3.1.2), which caught AI errors such as an award threshold of 3.4 instead of 3.30.
- **Test classes:** every member wrote tests for their classes, with expected QCA, progression and transcript values worked out by hand.
- **Manual and end-to-end testing:** wrong passwords, invalid menu choices and quitting mid-session in the CLI; full multi-user runs (Department setup, Faculty grading, Exam Board, Student transcript).
- **CSV robustness:** files with commas, quotes, empty fields and duplicate keys.
- **Integration:** compiling all code together after each merge and comparing test output before and after the package move.
- **Rejecting what didn't fit:** Anthony reverted all AI-written versions of his classes and rewrote them; Mohammed replaced password hashing and `ServiceLoader` with simpler versions; Arya kept a 0.0 QCA return instead of the suggested `OptionalDouble`.
- **Declarations reviewed:** each member checked their own declaration against their code and commit history.

## Anthony Coughlan

Classes owned: `Grade`, `Module`, `ModuleResult`, `Enrollment`, `Course`, `UndergraduateCourse`, `PostgraduateCourse`, `Transcript` (and their test classes).

### Part B: Individual AI Usage Declaration

| Item | Response |
|---|---|
| AI tools used | Claude (Claude Code, Anthropic), used inside VS Code / the Claude desktop app with access to the project repository. |
| Approximate frequency of use | One long working session over three days (28–30 Nov 2026). Most prompts were requests to review code I had just written ("how is X now"). |
| Tasks supported by AI | Planning the order to build my classes; explaining Java/OO concepts (enums, abstract classes, interfaces, `Map`, `Optional`, `Comparator`, lambdas, `protected`); step-by-step briefs for each class; reviewing my code and tests and pointing out bugs; writing `Transcript`, its test class and one block of `CourseTest`; moving files into the shared `ie.ul.ood` package; Javadoc comments; Git/GitHub help (branches, commits, pull requests). |
| How AI improved my work | Reviews caught real bugs in my code before they were committed: a null check in the wrong order in `Grade.fromText`, `Enrollment.results()` returning the internal list so it could be edited from outside, `hasCompleteResults()` giving the wrong answer, comparing Strings with `!=` in `addEnrollment`, and missing `@Override`/`return` statements. It also pushed me to test boundary values and to keep the design OO: validation in constructors, unmodifiable lists, one shared `classifyAward` in `Course`, and progression rules behind an interface. |
| Examples of AI outputs I modified or rejected | At the start the AI wrote all 8 of my classes unprompted. I rejected all of it, reverted it from the repository, and wrote the classes myself with the AI only explaining and reviewing. I corrected the AI's example award threshold (it used 3.4; the UL Handbook 2026/27 §2.6.2 says 3.30) and its suggested default minimum QCA by checking the handbook (§1.5.3). I kept magic numbers in `Module` against its suggestion to use constants. I chose a constructor parameter for `minimumQca` instead of its suggested constructor-chaining option. I removed the explanatory comments it added to `Transcript`, and changed values in the AI-written test block. |

#### Significant AI-Assisted Contributions (Individual)

| Artefact | Nature of AI Assistance | Changes Made by Student | Validation Method |
|---|---|---|---|
| `Grade`, `Module`, `ModuleResult`, `Enrollment`, `Course`, `UndergraduateCourse`, `PostgraduateCourse` | Explanations, step-by-step briefs and code review only. I wrote the code. | All code written by me. I fixed the bugs found in review and chose the validation ranges and handbook rules. | My own test classes for each, plus AI review of the test output |
| `CourseTest.java` (evaluateProgression block) | AI wrote the test block using lambda "fake" rules | Typed it in myself; changed the module name and grade; removed comments | Ran CourseTest; all 10 cases print the expected result |
| `Transcript.java`, `TranscriptTest.java` | AI wrote both classes at my request | Reviewed the code; removed the explanatory comments | Ran TranscriptTest (21 checks) and re-ran all other tests |
| Package move to `ie.ul.ood` | AI moved my files, added the `package` line and updated test constructors to use Mo's `Student`/`Faculty`/`Department` | Told it not to change anything else; I deleted the old placeholders | Compiled everything together and compared test output before and after the move |
| Javadoc on my 8 classes | AI wrote the Javadoc comments | Reviewed them | Checked the code was unchanged apart from comments; generated the Javadoc HTML |

### Part C: Significant Prompt Log

| Date | Prompt | Summary of response | How output was used | Modifications made | Outcome |
|---|---|---|---|---|---|
| 28 Nov | "Here is the UML and workload split between the three of us, how should I get this started?" | Suggested starting from a shared skeleton of the UML classes and an order to build them in. | I decided to build my own classes first on my own branch (`anthony/courses-records`) in dependency order: Grade → Module → ModuleResult → Course → Enrollment → Transcript. | Skipped the shared skeleton | Partially accepted |
| 28 Nov | "Did you now just give me the whole solution?" (after the AI wrote all 8 classes) | Confirmed it had, and offered options: keep it, keep parts, or revert and guide me instead. | I chose to revert everything and write the classes myself with explanations and reviews only. | All AI-written code removed (`git reset` and force push) | Rejected |
| 28 Nov | "Ok so I have made the file grade, Js tell me what needs to be in it such as constructors etc" | Explained an enum with fields (points, pass, compensatable, counts toward QCA), a constructor, getters and a `fromText` method. | Wrote `Grade` myself from the explanation. Review found the null check came after `isBlank()`, so null input crashed. | Fixed the check order; later removed the D2 grade | Partially accepted |
| 28 Nov | "ok what is the maximum and minimum amount of credits a module can offer?" | Discussed sensible validation ranges and suggested named constants. | Added validation to `Module` (credits 1–30, semester 1 or 2, teacher required). | Kept literal numbers instead of constants | Partially accepted |
| 28 Nov | "ok pushed it, what do I need for Enrollment?" | Explained that Enrollment and Course depend on each other and suggested splitting Course into two parts; described the fields and methods. | Built Course part 1 first, then Enrollment. My test showed `results()` exposed the internal list; review showed `hasCompleteResults()` logic was wrong. | Fixed with `List.copyOf` and a found-flag loop | Accepted |
| 28 Nov | "ok how is Course now and how do I work with Maps" | Explained `Map<Integer, List<Module>>` for the curriculum (`put`, `get`, `getOrDefault`, `containsKey`). | Wrote `addModule` and `modulesFor` using a map of year to modules. | None | Accepted |
| 29 Nov | Shared UL Handbook 2026/27 §2.6.2, §2.7.5 and §1.5.3 (award bands and minimum QCA) | Explained how to implement the bands top-down. Because undergraduate and taught postgraduate bands are identical, suggested moving `classifyAward` into `Course`. Gave two options for storing the minimum QCA. | Implemented the bands from the handbook. Moved `classifyAward` into `Course`. Stored `minimumQca` as a field passed through the constructor. | Used handbook values (corrected the AI's 3.4 example to 3.30); chose a constructor parameter over constructor chaining | Partially accepted |
| 30 Nov | "Ok so give me steps for course" | Step-by-step brief for progression: a `ProgressionRule` interface, a list of rules in `Course`, and `evaluateProgression` returning the most severe decision without recording it. | Wrote `addRule` and `evaluateProgression` myself. Review found I stored a rule instead of a decision and used `compareTo` as a boolean. | Fixed both | Accepted |
| 30 Nov | "can you just give me the code for it as I need to move onto transcript, Ill type it in manually" | AI wrote the `evaluateProgression` tests in `CourseTest` using lambda rules. | Typed it in; all 10 cases pass. | Changed module name and grade, removed comments | Accepted |
| 30 Nov | "Can you create the file here and I will have a look through it" (Transcript) | AI wrote `Transcript` and `TranscriptTest`: sorting by period, QCA via `QcaCalculator`, award classification, CLI formatting, rounding to two decimals. | Reviewed and committed both files. | Removed the explanatory comments | Accepted |
| 30 Nov | "Ok move my files into the folder but dont change my files except if there needs to be an explicit package declaration" | Moved my classes into `src/main/java/ie/ul/ood` with a `package` line, then updated test constructors to use Mo's classes. | Merged the team's code into one package on `main`. | Deleted the old placeholder classes | Accepted |
| 30 Nov | "does the brief say I need javadocs?" / "Can you add them to my files" | Confirmed the brief requires Javadoc, then added Javadoc to my 8 classes without changing code. | Committed in three smaller commits. | None | Accepted |

## Mohammed Hirez

Classes owned: `User`, `Student`, `Faculty`, `Department`, `Menu`, `CLI`, `CsvDatabase`, `AcademicAdapter`.

### Part B: Individual AI Usage Declaration

| Item | Response |
|---|---|
| **AI tools used** | Claude, ChatGPT |
| **Approximate frequency of use** | Used 2–3 times a week during the project, mainly when planning class design, hitting roadblocks, or brainstorming test scenarios. |
| **Tasks supported by AI** | • Brainstorming how to separate user roles and menus cleanly using inheritance. • Getting suggestions on how to decouple my CLI from my teammates' code so we could work without waiting on each other. • Brainstorming edge cases and test scenarios for CSV storage and menu navigation. • Debugging file writing issues and syntax errors. |
| **How AI improved my work** | Using AI felt like having a teaching assistant to bounce ideas off. Whenever I wasn't sure about the best way to structure something—like how to let Department, Faculty, and Student share basic account logic while keeping their menus completely separate—I asked AI for suggestions. It helped me realize that using an adapter interface was the best way to build the CLI early on without being blocked by unfinished teammate classes. I also used AI to ask for test ideas, specifically asking *"what edge cases could break a CSV database?"*, which helped me think of things like commas inside quotes, duplicate IDs, and what happens if the program stops while saving. Rather than letting AI write the project, I used it to reflect on different approaches, pick the cleanest solution, and guide my own testing. |
| **Examples of AI outputs I modified or rejected** | • **Rejected complex password hashing:** AI suggested a full cryptographic hashing setup with salt and hash algorithms. I rejected this because it made debugging and inspecting the demo CSV file difficult; I replaced it with a simple password check while keeping masked console input. • **Rejected over-engineered patterns:** AI initially suggested using Java's `ServiceLoader` with config files to load services. I simplified this to instantiate the adapter directly in `CLI.main` so my teammates could run the project easily from terminal without extra setup. • **Simplified generated code:** AI responses often included 50+ lines of helper methods and verbose comments. I trimmed out the clutter and wrote concise, readable versions myself. |

#### Significant AI-Assisted Contributions (Individual)

| Artefact | Nature of AI Assistance | Changes Made by Student | Validation Method |
|---|---|---|---|
| `User.java`, `Student.java`, `Faculty.java`, `Department.java` | Suggested an inheritance structure to separate common account data from role-specific menus. | Simplified password handling to plain text matching, added constructor validation, and built the individual role menus. | Tested by logging in as each user type and verifying they only see their allowed options. |
| `CsvDatabase.java` | Suggested strategies for handling CSV files safely without external libraries. | Implemented the file-saving logic using temporary files to prevent corrupting data, and added duplicate ID checks. | Tested with files containing commas, quotes, empty fields, and duplicate keys. |
| `CLI.java` & `Menu.java` | Suggested patterns for handling the interactive user input loop. | Built the login loop, added hidden password input for the console, and wrapped actions in try-catch blocks so invalid choices don't crash the CLI. | Manually tested wrong passwords, invalid menu numbers, and quitting at various points. |
| `AcademicAdapter.java` | Brainstormed how to connect the CLI to the team's academic domain classes once merged. | Wrote the methods to load CSV data into the team's domain objects, track repeat semesters, and handle attempt numbers. | Ran full multi-user test sessions (Department setup → Faculty grading → Exam Board → Student transcript). |


### Part C: Significant Prompt Log (Individual)

| Prompt | How Output Was Used (include a brief response summary) | Modifications Made | Outcome |
|---|---|---|---|
| *"I'm responsible for User accounts, CLI, and CSV storage, but my teammates haven't finished their course and grading logic yet. What's the best way to design my menus and CLI so they don't depend directly on their code?"* | AI suggested using the Adapter pattern: creating an interface for academic services so the CLI calls the interface, and writing a concrete adapter later once teammates' classes are ready. | I created `CLI.AcademicServices` with separate contracts for Student, Faculty, and Department, allowing me to build and test the entire CLI independently. | **Accepted** |
| *"The login system has complex password hashing suggestions. Since this is for a student coursework demo and we need to inspect the CSV easily, what’s a simpler way to handle passwords while keeping it realistic in the console?"* | AI suggested keeping plain-text passwords in the demo CSV, using `String.equals()` for comparison, and using `System.console().readPassword()` so passwords aren't shown on screen when typing. | Removed all hashing algorithms and dependencies, set an 8-character minimum, and added a fallback reader for IDEs where `System.console()` is null. | **Accepted** |
| *"What edge cases should I test for a CSV database handling student records to make sure it doesn't crash or corrupt data?"* | AI listed key failure points: commas inside names, quotes, empty lines, duplicate primary keys, and partial writes if the app closes unexpectedly. | Added duplicate ID checking before saving, implemented atomic file replacement using temporary files (`.tmp`), and added quotation handling. | **Accepted** |
| *"Now that my teammates finished Course, Enrollment, and ExamBoard, how should my adapter handle students repeating a semester or repeating a module attempt?"* | AI explained how to check past enrolments for the same year/semester to flag a repeat period, and how to count earlier results for the same module to determine if it is attempt 1 or attempt 2. | Implemented this directly in `AcademicAdapter.registerStudent` and `submitResult`, ensuring attempt numbers stay within the allowed range (1 or 2). | **Accepted** |

## Arya Gupta

Classes owned: `QcaCalculator`, `ExamBoard`, `ProgressionRule`, `QcaThresholdRule`, `AllModulesPassedRule`, `CompensationRule`, `ProgressionDecision`, `ProgressionStatus` (and their test classes).

### Part B: Individual AI Usage Declaration

| Item | Response |
|---|---|
| AI tools used | Claude (Anthropic), used in the Claude app as a tutor and reviewer. It did not have access to the repository; I pasted in code and files when I wanted feedback. |
| Approximate frequency of use | Used during implementation and documentation. Most prompts were questions about design decisions and the UL regulations, or requests to review code and tests I had written. |
| Tasks supported by AI | Explaining the UL QCA calculation and the progression/compensation rules in the Handbook of Academic Regulations; reviewing my UML design; discussing design trade-offs (return types, exception handling, enum values, immutability); reviewing my code and test classes; Java syntax questions (`trim()`, creating lists); GitHub Desktop help (merging my branch, a README conflict, missing files); drafting the team's CRC cards from the final code; drafting this declaration from the session and my test files. |
| How AI improved my work | Helped me understand compensation (not part of the US system) and turn the handbook rules into an algorithm. Pointed out edge cases to handle and test (no results vs all F grades, repeated modules, empty result lists, the 2.00 boundary). Flagged inconsistencies between my UML and code, and weaknesses in my tests (try blocks that pass silently if no exception is thrown). |
| Examples of AI outputs I modified or rejected | At the start the AI gave code skeletons for my classes; I asked it to stop generating code and only answer questions, and wrote the classes myself. Rejected its recommendation to return `OptionalDouble` from `QcaCalculator`; kept a `0.0` return for simplicity and documented it as an assumption. Added a null check but not the suggested threshold range check. Did not use its suggested `PROGRESSING / REPEATING / TERMINATED` statuses as given: added `PROGRESSING_WITH_COMPENSATION` and split repeats into `REPEAT_MODULES` and `REPEAT_YEAR`. Implemented only some of its suggested `ExamBoard` guards (no draft-decisions step, no no-results check in `studentsBelowMin`) and added semester validation of my own. |

#### Significant AI-Assisted Contributions (Individual)

| Artefact | Nature of AI Assistance | Changes Made by Student | Validation Method |
|---|---|---|---|
| `QcaCalculator` | Explanation of the QCA formula; suggested method structure and edge cases | Wrote all logic myself; chose to return 0.0 when no eligible results exist; Anthony later added rounding to two decimal places | `QcaCalculatorTest` (expected vs actual printed): no results (0.0), semester QCA (2.6), year 1 (3.07), year 2 (2.0), overall (2.8), empty list (0.0); expected values hand-calculated using Handbook 4.3.1.2 and grade table 2.5.2 |
| `QcaThresholdRule`, `CompensationRule` | Plain-language explanation of Handbook 1.5.3 and grade table 2.5.2 as an algorithm | Implemented the rules myself; added a null check only. Anthony later switched `QcaThresholdRule` to cumulative QCA | `RulesTest`: QcaThresholdRule on a passing record (PROGRESSING) and a QCA below 2.00 (REPEAT_YEAR); CompensationRule with no fails (PROGRESSING), D1 with QCA above 2.00 (PROGRESSING_WITH_COMPENSATION), D1 with QCA below 2.00 and an F (REPEAT_MODULES), and a null calculator (exception) |
| `AllModulesPassedRule` | Code review of my results loop | Kept my original loop and added trim() to tidy the reason; did not switch to List + String.join or add an empty-results guard | `RulesTest`: all modules passed (PROGRESSING) and a D1 grade (REPEAT_MODULES) |
| `ProgressionStatus` | Suggested replacing the ambiguous `FAILED` with clearer values | Added `PROGRESSING_WITH_COMPENSATION` and split repeats into `REPEAT_MODULES` and `REPEAT_YEAR`, and added `PENDING` and `ENROLLMENT_TERMINATED` (final values: `PENDING`, `PROGRESSING`, `PROGRESSING_WITH_COMPENSATION`, `REPEAT_MODULES`, `REPEAT_YEAR`, `ENROLLMENT_TERMINATED`) | Exercised through `RulesTest`, which checks the status each rule returns |
| `ProgressionDecision` | Advice on accessors, final fields and immutability | Implemented `getStatus()` and `getReason()`; added my own validation rejecting a null status and a blank reason; made both fields final, trim the reason and added `toString()` | `ProgressionDecisionTest`: getters return the constructor values; null status and blank reason are rejected with an exception |
| `ExamBoard` | Outline of method order and guards for the board workflow; no code generated | Wrote the class myself: constructor validation (including rejecting an invalid semester), `gatherEnrollments`, a completeness guard that stops `evaluateStudents` running early, `studentsBelowMin` and `overrideDecision`; skipped the draft-decisions step (decisions are recorded straight onto each enrollment and an override replaces them), saving through the CSV store, and skipping students with no results in `studentsBelowMin`; added a null check on `overrideDecision` and a "no decision yet" line in the report | `ExamBoardTest`: invalid semester rejected; gathers 2 enrollments; reports incomplete results and refuses to evaluate early; flags 1 student below the minimum (F + C3, QCA 1.0); prints the report; override changes the decision to REPEAT_MODULES |
| CRC cards document | AI drafted cards for all 24 classes from the final code on main | Each team member checks the cards for their own classes | Compared each card with its class's fields and methods |
| This AI usage declaration | AI drafted it from our session and filled in validation methods from my test classes | Edited entries and confirmed each one against my code | Checked every row against my code, tests and commit history |

### Part C: Significant Prompt Log

| Prompt | Summary of response | How output was used | Modifications made | Outcome |
|---|---|---|---|---|
| "heres my uml diagram and the project spec so ill be implementing the classes and u can guide me" | Listed design issues in the UML, suggested a build order, and gave code skeletons for my classes. | Used the build order and design points for my 8 classes. | Told it "you dont have to give me generated code like ill mostly j ask questions" and wrote the classes myself | Partially accepted |
| "so like how is the qca calculated at university of limerick?" | Explained the QPV table and QCA = sum of (QPV × credits) ÷ credits, with a worked example; said to check the current handbook. | Used the formula in `QcaCalculator`. | Checked it against Handbook 4.3.1.2 | Accepted |
| "if the QCA cant be calculated can i just return 0? does that hurt the design at all?" | Recommended `OptionalDouble`, since 0.0 is also the QCA of a student with all F grades. | Kept my 0.0 return; `ExamBoard` only evaluates complete results. | Documented as a design assumption | Rejected |
| "for the qca threshold rule i should be throwing exceptions when things are wrong right?" | Exceptions for invalid input (null, threshold out of range); a REPEAT decision, not an exception, for a low QCA. | Added a null input check. | Skipped the threshold range check | Partially accepted |
| "im from the US we dont have compensation what even is that" and "heres the handbook can u put it in more laymans terms i need to make this an algorithm" | Explained that D1/D2 still award credits, the minimum standard in §1.5.3 (cumulative QCA ≥ 2.00 and full credits), and an algorithm; corrected its own earlier award thresholds to the handbook's 3.30 / 2.90 / 2.50 / 2.00. | Designed `CompensationRule` and `QcaThresholdRule` around it. | Wrote my own implementation | Accepted |
| "based off the uml then in this class i think need accessor methods for status and reason? can u confirm" and "so then shouold i make them final?" | Confirmed getters, no setters, and final fields for an immutable decision. | Added getters and final fields. | Also added validation for a null status and blank reason | Accepted |
| "okay in all modules passed rule is this the right logic" | Reviewed my loop: check D1/D2 count as fails, empty result lists, repeated modules, and suggested `List` + `String.join`. | Made sure the logic I had implemented was correct. | None | Accepted |
| "regarding the progressionstatus enum i think it needs to be different than the current UML right cuz what is fail" | Suggested replacing `FAILED` (`PROGRESSING / REPEATING / TERMINATED`); later warned that a compensation status needs an `isProgressing()` check. | Replaced `FAILED` with clearer values. | Added `PROGRESSING_WITH_COMPENSATION`; used `REPEAT_MODULES` and `REPEAT_YEAR` plus `PENDING` and `ENROLLMENT_TERMINATED`, instead of a single `REPEATING` | Partially accepted |
| "for exam board i wanna clarify what im doing, so first function is throwing exceptions for null like invalid stuff. second gets the enrollments together. i just have to like basically put the whole thing together rihgt" | Confirmed the plan and outlined the remaining methods and guards (completeness check, skipping students with no results, override as the only source of TERMINATED). | Used the method order and the completeness guard. | Added semester validation of my own; skipped the draft-decisions step and the no-results check in `studentsBelowMin` | Partially accepted |
| "okay can u make me the ai log in this format for b ad c" and shared my test classes | Drafted this declaration and filled in validation methods from my tests; suggested extra test cases. | Used as the draft of this document. | Edited entries and confirmed the open items | Partially accepted |
| "give the crc cards" | Drafted CRC cards for all 24 classes from the code on main, grouped by owner. | Used as the team's CRC cards document. | Checked against the code | Accepted |
