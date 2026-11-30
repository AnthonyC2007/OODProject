# AI Usage – Mohammed

Classes owned: `User`, `Student`, `Faculty`, `Department`, `Menu`, `CLI`, `CsvDatabase`, `AcademicAdapter`.

## Part B: Individual AI Usage Declaration

| Item | Response |
|---|---|
| **AI tools used** | Claude, ChatGPT |
| **Approximate frequency of use** | Used 2–3 times a week during the project, mainly when planning class design, hitting roadblocks, or brainstorming test scenarios. |
| **Tasks supported by AI** | • Brainstorming how to separate user roles and menus cleanly using inheritance.<br>• Getting suggestions on how to decouple my CLI from my teammates' code so we could work without waiting on each other.<br>• Brainstorming edge cases and test scenarios for CSV storage and menu navigation.<br>• Debugging file writing issues and syntax errors. |
| **How AI improved my work** | Using AI felt like having a teaching assistant to bounce ideas off. Whenever I wasn't sure about the best way to structure something—like how to let Department, Faculty, and Student share basic account logic while keeping their menus completely separate—I asked AI for suggestions. It helped me realize that using an adapter interface was the best way to build the CLI early on without being blocked by unfinished teammate classes. I also used AI to ask for test ideas, specifically asking *"what edge cases could break a CSV database?"*, which helped me think of things like commas inside quotes, duplicate IDs, and what happens if the program stops while saving. Rather than letting AI write the project, I used it to reflect on different approaches, pick the cleanest solution, and guide my own testing. |
| **Examples of AI outputs I modified or rejected** | • **Rejected complex password hashing:** AI suggested a full cryptographic hashing setup with salt and hash algorithms. I rejected this because it made debugging and inspecting the demo CSV file difficult; I replaced it with a simple password check while keeping masked console input.<br>• **Rejected over-engineered patterns:** AI initially suggested using Java's `ServiceLoader` with config files to load services. I simplified this to instantiate the adapter directly in `CLI.main` so my teammates could run the project easily from terminal without extra setup.<br>• **Simplified generated code:** AI responses often included 50+ lines of helper methods and verbose comments. I trimmed out the clutter and wrote concise, readable versions myself. |

### Significant AI-Assisted Contributions (Individual)

| Artefact | Nature of AI Assistance | Changes Made by Student | Validation Method |
|---|---|---|---|
| `User.java`, `Student.java`, `Faculty.java`, `Department.java` | Suggested an inheritance structure to separate common account data from role-specific menus. | Simplified password handling to plain text matching, added constructor validation, and built the individual role menus. | Tested by logging in as each user type and verifying they only see their allowed options. |
| `CsvDatabase.java` | Suggested strategies for handling CSV files safely without external libraries. | Implemented the file-saving logic using temporary files to prevent corrupting data, and added duplicate ID checks. | Tested with files containing commas, quotes, empty fields, and duplicate keys. |
| `CLI.java` & `Menu.java` | Suggested patterns for handling the interactive user input loop. | Built the login loop, added hidden password input for the console, and wrapped actions in try-catch blocks so invalid choices don't crash the CLI. | Manually tested wrong passwords, invalid menu numbers, and quitting at various points. |
| `AcademicAdapter.java` | Brainstormed how to connect the CLI to the team's academic domain classes once merged. | Wrote the methods to load CSV data into the team's domain objects, track repeat semesters, and handle attempt numbers. | Ran full multi-user test sessions (Department setup $\rightarrow$ Faculty grading $\rightarrow$ Exam Board $\rightarrow$ Student transcript). |

---

## Part C: Significant Prompt Log (Individual)

| Prompt | How Output Was Used (include a brief response summary) | Modifications Made | Outcome |
|---|---|---|---|
| *"I'm responsible for User accounts, CLI, and CSV storage, but my teammates haven't finished their course and grading logic yet. What's the best way to design my menus and CLI so they don't depend directly on their code?"* | AI suggested using the Adapter pattern: creating an interface for academic services so the CLI calls the interface, and writing a concrete adapter later once teammates' classes are ready. | I created `CLI.AcademicServices` with separate contracts for Student, Faculty, and Department, allowing me to build and test the entire CLI independently. | **Accepted** |
| *"The login system has complex password hashing suggestions. Since this is for a student coursework demo and we need to inspect the CSV easily, what’s a simpler way to handle passwords while keeping it realistic in the console?"* | AI suggested keeping plain-text passwords in the demo CSV, using `String.equals()` for comparison, and using `System.console().readPassword()` so passwords aren't shown on screen when typing. | Removed all hashing algorithms and dependencies, set an 8-character minimum, and added a fallback reader for IDEs where `System.console()` is null. | **Accepted** |
| *"What edge cases should I test for a CSV database handling student records to make sure it doesn't crash or corrupt data?"* | AI listed key failure points: commas inside names, quotes, empty lines, duplicate primary keys, and partial writes if the app closes unexpectedly. | Added duplicate ID checking before saving, implemented atomic file replacement using temporary files (`.tmp`), and added quotation handling. | **Accepted** |
| *"Now that my teammates finished Course, Enrollment, and ExamBoard, how should my adapter handle students repeating a semester or repeating a module attempt?"* | AI explained how to check past enrolments for the same year/semester to flag a repeat period, and how to count earlier results for the same module to determine if it is attempt 1 or attempt 2. | Implemented this directly in `AcademicAdapter.registerStudent` and `submitResult`, ensuring attempt numbers stay within the allowed range (1 or 2). | **Accepted** |
