## Smart Expense Tracker – Java Desktop Application

A desktop-based expense management application developed using Java Swing and MySQL. The application helps users manage daily transactions, monitor income and expenses, visualize spending patterns, and manage monthly budgets.

### Tech Stack
- Java 23
- Java Swing
- MySQL
- JDBC
- Maven
- JFreeChart

### Features
- Interactive dashboard displaying total income, expenses, and current balance.
- Add, view, update, and delete income and expense transactions.
- Category-wise expense visualization using pie charts.
- Monthly spending analysis using bar charts.
- Monthly budget management.
- MySQL database integration for persistent storage.

### Database
The application uses four main tables:
- Users
- Categories
- Transactions
- Budgets

Additional database features include SQL views, stored procedures, triggers, and analytical queries.

### Run Locally

1. Install Java JDK 23, Maven, and MySQL Server.
2. Create the `smartexpensetracker` database using the provided SQL scripts.
3. Configure the `DB_USER` and `DB_PASSWORD` environment variables.
4. Build the project:

   `mvn clean compile`

5. Launch the application:

   `mvn exec:java "-Dexec.mainClass=com.smartexpense.app.Main"`

### Project Structure
- `src/` – Java application source code.
- `database SQL files` – Original MySQL schema, queries, procedures, triggers, and views.
- `screenshots/` – Application screenshots.
- `pom.xml` – Maven configuration.


## Application Screenshots

### Dashboard
Displays total income, expenses, current balance, category-wise expenses and monthly spending.

![Dashboard](screenshots/dashboard.png)

### Transaction Management
Supports adding, viewing, editing and deleting income and expense transactions.

![Transactions](screenshots/transactions.png)

### Budget Management
Displays category-wise monthly budgets, amount spent and remaining budget.

![Budgets](screenshots/budgets.png)


### Note
This project is intended for educational and personal expense-management purposes.