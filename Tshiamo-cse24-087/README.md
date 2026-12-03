# Banking System OOAD Assignment

Fresh JavaFX implementation based on `OOAD-Java Assignment-2026.pdf`.

## Assignment rules captured so far

- Savings accounts accept deposits, pay 0.05% monthly interest, and do not allow withdrawals.
- Investment accounts allow deposits and withdrawals, require BWP 500 to open, and pay 5% monthly interest.
- Cheque accounts allow deposits and withdrawals and require customer employment details.
- A customer may hold multiple accounts; each account belongs to one customer.
- The design should demonstrate abstraction, encapsulation, inheritance, interfaces, polymorphism, overriding, and overloading.
- The implementation is to use Java and JavaFX, with JDBC persistence and at least ten sample records.

## Planned structure

- `src/main/java`: model, view, controller, service, and DAO packages.
- `src/main/resources`: JavaFX FXML and stylesheets.
- `docs`: requirements and UML source diagrams.
- `docs/INTERVIEW_RECORD.md`: complete from an actual mock client interview; no interview has been represented as completed yet.

## Run

Run from the project root with JDK 21 and the JavaFX SDK installed:

```powershell
./run.ps1
```

The script compiles the classes and starts the app using the local JavaFX SDK and SQLite JDBC dependency. In IntelliJ, open this folder and load `pom.xml` as a Maven project so the class files appear as Java classes. The SQLite database is `banking-assignment.db` in the project root.

## Demo sign-ins

| Role | Username | Password |
| --- | --- | --- |
| Customer | `customer1` | `1234` |
| Customer | `customer2` | `1234` |
| Employee | `employee1` | `emp123` |

The fresh demo database seeds ten accounts across four customers. It is created on first launch and is separate from the earlier project database.

## Assignment deliverables still needing personal input

- Add your name and student registration number to a final title page.
- Conduct and record the required mock interview in `docs/INTERVIEW_RECORD.md`.
- Review the draft requirements and UML against that interview.
- Record actual integration check outcomes in the report; no unrun results are claimed.
# Banking System OOAD Assignment

The new Banking System project is at the root of this IntelliJ project. The old `BMS` folder has been removed.

## Run in IntelliJ

Open the project root, reload `pom.xml` as a Maven project, open `src/main/java/banking/Main.java`, then click the green Run triangle beside `main`. `Main` is a classpath-safe launcher for the JavaFX window. The optional `run.ps1` script remains available, but is not required.

Demo accounts are `customer1` / `1234` and `employee1` / `emp123`.
