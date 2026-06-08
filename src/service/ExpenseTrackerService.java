package scdLabGraded.service;

import scdLabGraded.exception.EmptyFieldException;
import scdLabGraded.exception.InvalidAmountException;
import scdLabGraded.model.Transaction;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class implementing the business logic for the Expense Tracker.
 * Manages transaction lists strictly in-memory.
 */
public class ExpenseTrackerService {
    private final List<Transaction> transactions;
    private int nextId;

    /**
     * Constructor for ExpenseTrackerService.
     */
    public ExpenseTrackerService() {
        this.transactions = new ArrayList<>();
        this.nextId = 1;
    }

    /**
     * Validates transaction inputs.
     */
    public void validateInput(String title, Double amount, String category, LocalDate date, String type)
            throws EmptyFieldException, InvalidAmountException {
        if (title == null || title.trim().isEmpty()) {
            throw new EmptyFieldException("Transaction title cannot be empty.");
        }
        if (category == null || category.trim().isEmpty() || category.equalsIgnoreCase("Select Category")) {
            throw new EmptyFieldException("Please select or enter a valid category.");
        }
        if (type == null || type.trim().isEmpty()) {
            throw new EmptyFieldException("Transaction type cannot be empty.");
        }
        if (date == null) {
            throw new EmptyFieldException("Transaction date cannot be empty.");
        }
        if (amount == null) {
            throw new InvalidAmountException("Transaction amount cannot be empty.");
        }
        if (amount <= 0) {
            throw new InvalidAmountException("Transaction amount must be a positive number greater than zero.");
        }
    }

    /**
     * Adds a new transaction to the tracker.
     */
    public Transaction addTransaction(String title, double amount, String category, LocalDate date, String type)
            throws EmptyFieldException, InvalidAmountException {
        validateInput(title, amount, category, date, type);
        Transaction transaction = new Transaction(nextId++, title, amount, category, date, type);
        transactions.add(transaction);
        return transaction;
    }

    /**
     * Edits an existing transaction.
     */
    public void editTransaction(int id, String title, double amount, String category, LocalDate date, String type)
            throws EmptyFieldException, InvalidAmountException {
        validateInput(title, amount, category, date, type);
        Transaction transaction = getTransactionById(id);
        if (transaction != null) {
            transaction.setTitle(title);
            transaction.setAmount(amount);
            transaction.setCategory(category);
            transaction.setDate(date);
            transaction.setType(type);
        }
    }

    /**
     * Deletes a transaction by ID.
     */
    public boolean deleteTransaction(int id) {
        return transactions.removeIf(t -> t.getId() == id);
    }

    /**
     * Finds a transaction by its unique ID.
     */
    public Transaction getTransactionById(int id) {
        for (Transaction t : transactions) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }

    /**
     * Returns all transactions.
     */
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    /**
     * Calculates the total income from transactions.
     */
    public double getTotalIncome() {
        return transactions.stream()
                .filter(t -> t.getType().equalsIgnoreCase("Income"))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    /**
     * Calculates the total expenses from transactions.
     */
    public double getTotalExpenses() {
        return transactions.stream()
                .filter(t -> t.getType().equalsIgnoreCase("Expense"))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    /**
     * Calculates current balance (Income - Expense).
     */
    public double getCurrentBalance() {
        return getTotalIncome() - getTotalExpenses();
    }

    /**
     * Performs a combined search and filter.
     */
    public List<Transaction> searchAndFilter(String titleQuery, String category, String type, LocalDate date) {
        return transactions.stream()
                .filter(t -> {
                    if (titleQuery != null && !titleQuery.trim().isEmpty()) {
                        return t.getTitle().toLowerCase().contains(titleQuery.toLowerCase().trim());
                    }
                    return true;
                })
                .filter(t -> {
                    if (category != null && !category.trim().isEmpty() && !category.equalsIgnoreCase("All")) {
                        return t.getCategory().equalsIgnoreCase(category.trim());
                    }
                    return true;
                })
                .filter(t -> {
                    if (type != null && !type.trim().isEmpty() && !type.equalsIgnoreCase("All")) {
                        return t.getType().equalsIgnoreCase(type.trim());
                    }
                    return true;
                })
                .filter(t -> {
                    if (date != null) {
                        return t.getDate().equals(date);
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }
}
