# AI Usage – Mohammed

Classes owned: `User`, `Student`, `Faculty`, `Department`, `Menu`, `CLI`, `CsvDatabase`, `AcademicAdapter`.

## Part B: Individual AI Usage Declaration

| Item | Response |
|---|---|
| **AI tools used** | ChatGPT, Claude |
| **Approximate frequency of use** | Used a few times a week during the coding and testing phases. |
| **Tasks supported by AI** | Explaining Java concepts, structuring the CLI menus, debugging CSV file reading/writing, and generating test cases. |
| **How AI improved my work** | It helped speed up development by giving starting skeletons for classes, suggesting ways to organize role menus, and helping find small bugs in file handling. |
| **Examples of AI outputs I modified or rejected** | The AI originally suggested a complex password hashing setup which was too complicated for a local student demo, so I changed it to simple text comparison. It also wrote too many unnecessary comments and overly complicated methods that I simplified or removed. |

### Significant AI-Assisted Contributions (Individual)

| Artefact | Nature of AI Assistance | Changes Made by Student | Validation Method |
|---|---|---|---|
| `User.java`, `Student.java`, `Faculty.java`, `Department.java` | Provided initial class skeletons and inheritance ideas | Added constructor checks, simplified login logic, and connected role menus | Manual testing with different logins |
| `CsvDatabase.java` | Helped with CSV reading and writing logic | Adjusted the file handling for our data format and added checks for duplicate IDs | Tested loading and saving CSV files |
| `CLI.java` & `Menu.java` | Suggested patterns for handling console menus | Structured the options for each role and handled invalid inputs so it doesn't crash | Ran the CLI and tested menu options |
| `AcademicAdapter.java` | Provided ideas for connecting the CLI to the academic classes | Wrote the methods to read and update data across the team's classes | Tested end-to-end with sample student data |

---

## Part C: Significant Prompt Log (Individual)

| Prompt | How Output Was Used | Modifications Made | Outcome |
|---|---|---|---|
| *"How should I structure an abstract User class with different roles like Student and Faculty in Java?"* | AI explained using an abstract `User` class with subclasses for `Student`, `Faculty`, and `Department`. | Kept only the fields and methods needed for our project and added role-specific menus. | **Accepted** |
| *"How can I read and write CSV files safely in Java without external libraries?"* | AI provided examples using `BufferedReader` and `BufferedWriter` with basic comma separation. | Added checks for commas, quotes, and duplicate keys so records wouldn't get overwritten. | **Partially Accepted** |
| *"How can I make a simple CLI menu loop that lets users log in and choose options based on their role?"* | AI suggested a while loop checking the user's role and displaying different options. | Customized the menus for each role and added error handling for wrong inputs. | **Accepted** |
| *"How do I connect a CLI interface to external classes using an adapter pattern?"* | AI explained how an adapter class can implement an interface to bridge two different parts of a program. | Simplified the adapter to connect our CLI directly to the team's course, result, and transcript classes. | **Accepted** |
