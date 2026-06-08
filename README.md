# Expense Tracker Semester Project

A Java Swing desktop application designed for managing and tracking personal finance transactions (Income and Expenses). This application features a graphical user interface, real-time balance calculations, transaction search/filter functionality, and runs entirely in-memory.

## Features

- **Real-Time Dashboard**: Displays real-time calculations for **Total Income**, **Total Expenses**, and **Current Balance**.
- **Transaction Management**: Add, edit, or delete transaction entries (Title, Amount, Category, Date, and Type).
- **Categorization**: Group transactions using pre-defined categories (Salary, Freelance, Food, Rent, Utilities, Entertainment, Travel, and Other).
- **Search & Filter**: Find transactions dynamically using text search by title, or filter by category, transaction type, or specific date.
- **In-Memory Store**: Runs completely in-memory (does not require external database setup), making it lightweight and fast for development and grading.
- **Robust Unit Testing**: Includes JUnit 5 unit tests verifying service behaviors and validation logic.

## Project Structure

```text
Expense Tracker/
├── src/
│   ├── model/
│   │   └── Transaction.java            # Transaction data model (POJO)
│   ├── service/
│   │   └── ExpenseTrackerService.java  # Core business logic, validation, and calculations
│   ├── ui/
│   │   └── ExpenseTrackerGUI.java      # Swing-based desktop user interface
│   └── test/
│       └── ExpenseTrackerServiceTest.java # JUnit 5 test cases
├── Expense Tracker.iml                 # IntelliJ IDEA module file
└── .gitignore                          # Version control ignore configuration
