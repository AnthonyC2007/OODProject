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

## Connect the academic code

Implement `CLI.AcademicServices` using the team’s course, enrolment, transcript, QCA and exam board code. The interface combines three role-specific contracts.

| Contract | Integration |
| --- | --- |
| `Student.Records` | Produce a transcript and return current and cumulative QCA for the signed-in student ID. Use `OptionalDouble.empty()` when there is no QCA. |
| `Faculty.Records` | List assigned module codes, submit a grade for a student’s study period, and produce authorised faculty transcript views. Recheck assignment and permissions when writing a result. |
| `Department.Operations` | Add courses and modules, register students and run exam boards for the supplied department code. Validate department ownership, enrolment and progression rules in the academic services. |

Give the adapter to the application at startup.

~~~java
CsvDatabase<User> accounts = CLI.openAccounts(Path.of("data/demo-accounts.csv"), academicServices);
new CLI(inputReader, outputWriter, accounts).run();
~~~

For launching through `CLI.main`, an adapter can also be registered with Java’s `ServiceLoader` using `META-INF/services/ie.ul.ood.CLI$AcademicServices` and its fully qualified class name.

Without an academic adapter, the CLI can provision accounts, authenticate users and switch role menus. Academic commands report that the services are disconnected. Student account creation and student enrolment are separate department actions.

`CsvDatabase.open(...)` also works for other record types. Supply your own header, stable ID accessor and `RowCodec<T>` for reading and writing the fields.
