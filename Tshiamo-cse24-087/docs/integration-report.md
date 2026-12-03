# Integration and Verification Report

## Integrated flow

The application connects the JavaFX boundary, controller, service, JDBC repository, and SQLite database for sign-in and account operations. The customer flow supports account listing, opening accounts, deposits, eligible withdrawals, and transaction history. Employee sign-in provides customer selection and monthly interest application.

## Checks to record

Complete this section after running the app and checking these paths. Do not report an outcome until it has been observed.

| Check | Expected result | Observed outcome |
| --- | --- | --- |
| Customer sign-in | Customer account list appears | To be completed |
| Employee sign-in | Customer selector and account list appear | To be completed |
| Deposit | Balance and transaction history update | To be completed |
| Savings withdrawal | Rejected with clear message | To be completed |
| Investment opening below BWP 500 | Rejected | To be completed |
| Cheque opening for customer without employment details | Rejected | To be completed |
| Monthly interest | Eligible balance and history update | To be completed |
