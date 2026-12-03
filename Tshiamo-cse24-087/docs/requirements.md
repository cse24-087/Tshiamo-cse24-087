# Requirements Elicitation

> Draft derived from the assignment brief. The functional requirements and quality requirements should be reviewed against the student's actual mock client interview before submission.

## Functional requirements

1. The system shall allow a customer to register and authenticate.
2. The system shall allow an authenticated customer to open savings, investment, and cheque accounts, subject to each account's opening rules.
3. The system shall associate every account with exactly one customer and allow a customer to hold multiple accounts.
4. The system shall allow deposits into any supported account.
5. The system shall reject withdrawals from savings accounts and allow withdrawals from investment and cheque accounts when sufficient funds are available.
6. The system shall require an initial deposit of at least BWP 500 for an investment account.
7. The system shall require employer name and employer address before opening a cheque account.
8. The system shall calculate monthly interest at 0.05% for savings accounts and 5% for investment accounts.
9. The system shall retain customers, accounts, and transaction history in a JDBC-accessible database.
10. The system shall provide an employee-facing view for reviewing customer and account information.

## Non-functional requirements

1. **Security:** Authentication credentials shall not be stored as plain text; database access shall use parameterized SQL.
2. **Usability:** The JavaFX interface shall present clear labels, validation feedback, and account balances.
3. **Reliability:** Failed transactions shall not leave account balances partially updated.
4. **Maintainability:** GUI, controller, business logic, and persistence responsibilities shall be separated into layers.
5. **Performance:** Common login, account lookup, and transaction operations should respond promptly for the assignment's sample dataset.
6. **Portability:** The application shall run on a supported JDK with Maven-managed dependencies.
7. **Data integrity:** Account ownership and transaction references shall be enforced by database constraints.

## Actors and primary use cases

- **Customer:** register, log in, view accounts, open account, deposit funds, withdraw eligible funds, view transaction history.
- **Employee:** log in, view customers, review accounts, apply monthly interest.

## Interview record status

The assignment requires an appendix containing a mock client interview. This section is intentionally not fabricated. Record the actual questions, answers, date, and interviewee here after conducting the conversation.
