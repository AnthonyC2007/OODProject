
[200~# UL Student Records System (CS4013)

Java command-line student records system for UL: programmes, modules, results,
QCA calculation, transcripts and progression decisions. All data stored as CSV.

## Team
- Anthony Coughlan
- Mohammed Hirez: user accounts, role menus, CLI and CSV storage (`User`, `Menu`, `CLI`, `Student`, `Faculty`, `Department`, `CsvDatabase`)
- (add names)

## Project layout
- `src/`  – Java source (one class per file)
- `data/` – CSV data files with test data
- `docs/` – CRC cards, UML diagram, help file, AI usage logs

## How to run
```sh
mkdir -p build/classes
javac --release 21 -d build/classes src/main/java/ie/ul/ood/*.java
java -cp build/classes ie.ul.ood.CLI --add-department data/demo-accounts.csv
java -cp build/classes ie.ul.ood.CLI data/demo-accounts.csv
```
See [docs/accounts-cli-csv.md](docs/accounts-cli-csv.md) for the account CLI and how to connect the academic code through `CLI.AcademicServices`.

## Assumptions
_Regulations implemented and assumptions made will be documented here._

