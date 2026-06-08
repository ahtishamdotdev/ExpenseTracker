package scdLabGraded.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import scdLabGraded.exception.EmptyFieldException;
import scdLabGraded.exception.InvalidAmountException;
import scdLabGraded.model.Transaction;
import scdLabGraded.service.ExpenseTrackerService;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 test cases for validating core business logic in ExpenseTrackerService.
 * Runs completely in-memory.
 */
public class ExpenseTrackerServiceTest {
    private ExpenseTrackerService service;

    @BeforeEach
    public void setUp() {
        // Setup service directly without repository parameters
        service = new ExpenseTrackerService();
    }

    // 1. Test adding a valid transaction
    @Test
    public void testAddTransactionSuccess() throws Exception {
        Transaction t = service.addTransaction("Salary", 5000.0, "Job", LocalDate.now(), "Income");
        assertNotNull(t);
        assertEquals(1, t.getId());
        assertEquals("Salary", t.getTitle());
        assertEquals(5000.0, t.getAmount());
        assertEquals(1, service.getTransactions().size());
    }

    // 2. Test adding transaction with empty title throws EmptyFieldException
    @Test
    public void testAddTransactionEmptyTitle() {
        assertThrows(EmptyFieldException.class, () -> {
            service.addTransaction("", 100.0, "Food", LocalDate.now(), "Expense");
        });
        assertThrows(EmptyFieldException.class, () -> {
            service.addTransaction("   ", 100.0, "Food", LocalDate.now(), "Expense");
        });
    }

    // 3. Test adding transaction with empty category throws EmptyFieldException
    @Test
    public void testAddTransactionEmptyCategory() {
        assertThrows(EmptyFieldException.class, () -> {
            service.addTransaction("Lunch", 15.0, "", LocalDate.now(), "Expense");
        });
        assertThrows(EmptyFieldException.class, () -> {
            service.addTransaction("Lunch", 15.0, "Select Category", LocalDate.now(), "Expense");
        });
    }

    // 4. Test adding transaction with negative or zero amount throws InvalidAmountException
    @Test
    public void testAddTransactionInvalidAmount() {
        assertThrows(InvalidAmountException.class, () -> {
            service.addTransaction("Lunch", -15.0, "Food", LocalDate.now(), "Expense");
        });
        assertThrows(InvalidAmountException.class, () -> {
            service.addTransaction("Lunch", 0.0, "Food", LocalDate.now(), "Expense");
        });
    }

    // 5. Test deleting a transaction
    @Test
    public void testDeleteTransaction() throws Exception {
        Transaction t = service.addTransaction("Salary", 5000.0, "Job", LocalDate.now(), "Income");
        assertTrue(service.deleteTransaction(t.getId()));
        assertEquals(0, service.getTransactions().size());
        assertFalse(service.deleteTransaction(999)); // Deleting non-existing id
    }

    // 6. Test balance calculation
    @Test
    public void testBalanceCalculation() throws Exception {
        service.addTransaction("Salary", 5000.0, "Job", LocalDate.now(), "Income");
        service.addTransaction("Groceries", 200.0, "Food", LocalDate.now(), "Expense");
        service.addTransaction("Freelance", 800.0, "Job", LocalDate.now(), "Income");
        service.addTransaction("Rent", 1200.0, "Housing", LocalDate.now(), "Expense");

        assertEquals(5800.0, service.getTotalIncome());
        assertEquals(1400.0, service.getTotalExpenses());
        assertEquals(4400.0, service.getCurrentBalance());
    }

    // 7. Test editing a transaction
    @Test
    public void testEditTransaction() throws Exception {
        Transaction t = service.addTransaction("Groceries", 200.0, "Food", LocalDate.now(), "Expense");
        service.editTransaction(t.getId(), "Supermarket Groceries", 250.0, "Food", LocalDate.now(), "Expense");

        Transaction updated = service.getTransactionById(t.getId());
        assertEquals("Supermarket Groceries", updated.getTitle());
        assertEquals(250.0, updated.getAmount());
    }

    // 8. Test search by title functionality
    @Test
    public void testSearchByTitle() throws Exception {
        service.addTransaction("Freelance Web", 1000.0, "Job", LocalDate.now(), "Income");
        service.addTransaction("Grocery shopping", 150.0, "Food", LocalDate.now(), "Expense");
        service.addTransaction("Free ticket", 0.01, "Gift", LocalDate.now(), "Income");

        List<Transaction> results = service.searchAndFilter("free", "All", "All", null);
        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(t -> t.getTitle().equals("Freelance Web")));
        assertTrue(results.stream().anyMatch(t -> t.getTitle().equals("Free ticket")));
    }

    // 9. Test filtering by category, type, and date
    @Test
    public void testFiltering() throws Exception {
        LocalDate date1 = LocalDate.of(2026, 6, 1);
        LocalDate date2 = LocalDate.of(2026, 6, 2);

        service.addTransaction("Freelance", 1000.0, "Job", date1, "Income");
        service.addTransaction("Rent", 1200.0, "Housing", date1, "Expense");
        service.addTransaction("Lunch", 20.0, "Food", date2, "Expense");

        // Filter by category
        List<Transaction> jobCategory = service.searchAndFilter(null, "Job", "All", null);
        assertEquals(1, jobCategory.size());

        // Filter by type
        List<Transaction> expenses = service.searchAndFilter(null, "All", "Expense", null);
        assertEquals(2, expenses.size());

        // Filter by date
        List<Transaction> date1Tx = service.searchAndFilter(null, "All", "All", date1);
        assertEquals(2, date1Tx.size());
    }

    // 10. Test editing a non-existing transaction (boundary case)
    @Test
    public void testEditNonExistingTransaction() throws Exception {
        service.addTransaction("Salary", 5000.0, "Job", LocalDate.now(), "Income");
        // Try to edit an ID that doesn't exist
        service.editTransaction(999, "Rent", 1200.0, "Housing", LocalDate.now(), "Expense");
        
        // Assert salary is still unchanged and database size is 1
        assertEquals(1, service.getTransactions().size());
        assertEquals("Salary", service.getTransactionById(1).getTitle());
    }
}
