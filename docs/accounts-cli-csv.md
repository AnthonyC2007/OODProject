# Academic progression system

Mohammed’s Java 21 implementation of the seven types assigned in the team UML. It uses the JDK alone.

## Run locally

From the repository root, compile the sources into a separate build directory.

~~~sh
mkdir -p build/classes
javac --release 21 -d build/classes src/main/java/ie/ul/ood/*.java
java -cp build/classes ie.ul.ood.CLI --add-department data/demo-accounts.csv
java -cp build/classes ie.ul.ood.CLI data/demo-accounts.csv
~~~

Create a department account with a made-up password of at least eight characters. Sign in with that account and choose **Add a student account**. You can provision a faculty account with the same CLI by passing `--add-faculty` and the CSV path. Use `0` to log out, `q` to exit from a role menu, or `:quit` at the login prompt.

Account IDs and logins must be unique. Logins are case-insensitive. The demo CSV stores passwords as plain text, and sign-in compares them with `String.equals()`. A Java console hides typed passwords. CSV updates are written atomically, and the store checks the header, field counts and duplicate keys when loading. If you used the previous version, create your demo accounts again in `data/demo-accounts.csv`.

## Javadoc

The generated HTML is not committed. To build it, run this from the repository root with JDK 21 or later, then open `docs/javadoc/index.html`.

~~~sh
javadoc --release 21 -Xdoclint:all -Werror -notimestamp \
  -windowtitle "Academic Progression System API" -doctitle "Academic Progression System API" \
  -d docs/javadoc src/main/java/ie/ul/ood/*.java
~~~

## Academic adapter

`AcademicAdapter` implements `CLI.AcademicServices` with the team’s `Course`, `Module`, `Enrollment`, `ModuleResult`, `Transcript`, `QcaCalculator` and `ExamBoard` classes. `CLI.main` creates it, so every role menu works without extra setup.

| Contract | What the adapter does |
| --- | --- |
| `Student.Records` | Builds the student’s `Transcript`. Current QCA is the latest study period; cumulative QCA covers every period. |
| `Faculty.Records` | Lists the modules assigned to the lecturer. A grade is saved only if the lecturer teaches that module in the student’s registered period and no exam-board decision exists yet. A lecturer can view transcripts only for students on their modules. |
| `Department.Operations` | Adds courses (UG or PG, minimum QCA 2.00) and modules, registers students, and runs the exam board. A department can change only its own courses. A second registration for the same year of study and semester is marked as a repeat, and a second result for a module is recorded as attempt 2. |

The academic data is saved next to the accounts file: `courses.csv`, `modules.csv`, `enrollments.csv` (including exam-board decisions) and `results.csv`.

Typical order: department adds a student account, a course, its modules and the registration; faculty submit every grade for the period; the department runs the exam board; the student views the transcript and QCA.

`CsvDatabase.open(...)` also works for other record types. Supply your own header, stable ID accessor and `RowCodec<T>` for reading and writing the fields.
