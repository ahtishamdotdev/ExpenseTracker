package scdLabGraded.ui;

import scdLabGraded.exception.EmptyFieldException;
import scdLabGraded.exception.InvalidAmountException;
import scdLabGraded.model.Transaction;
import scdLabGraded.service.ExpenseTrackerService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Standard university-style Java Swing GUI for the Expense Tracker Application.
 * Displays all dashboard summaries, forms, search controls, and tables on a single screen.
 * Runs completely in-memory (no file saving/loading).
 */
public class ExpenseTrackerGUI extends JFrame {
    private final ExpenseTrackerService service;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Dashboard Labels
    private JLabel totalIncomeLabel;
    private JLabel totalExpenseLabel;
    private JLabel currentBalanceLabel;

    // Table Components
    private DefaultTableModel tableModel;
    private JTable transactionsTable;

    // Form Components
    private JTextField titleField;
    private JTextField amountField;
    private JComboBox<String> categoryComboBox;
    private JTextField dateField;
    private JComboBox<String> typeComboBox;
    private JButton submitButton;
    private JButton clearButton;

    // Search and Filter Components
    private JTextField searchField;
    private JComboBox<String> filterCategoryComboBox;
    private JComboBox<String> filterTypeComboBox;
    private JTextField filterDateField;

    // State
    private boolean isEditMode = false;
    private int editingTransactionId = -1;

    public ExpenseTrackerGUI() {
        // Initialize service directly
        this.service = new ExpenseTrackerService();

        // Frame configuration
        setTitle("Expense Tracker Semester Project");
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Build the layout
        initUI();
        refreshUI();
    }

    private void initUI() {
        // Main panel with padding
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 1. NORTH: Dashboard Panel (Simple Summary Labels)
        JPanel dashboardPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        dashboardPanel.setBorder(BorderFactory.createTitledBorder("Dashboard"));

        JPanel incPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        incPanel.add(new JLabel("Total Income: "));
        totalIncomeLabel = new JLabel("$0.00");
        totalIncomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalIncomeLabel.setForeground(new Color(0, 128, 0)); // Green
        incPanel.add(totalIncomeLabel);

        JPanel expPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        expPanel.add(new JLabel("Total Expenses: "));
        totalExpenseLabel = new JLabel("$0.00");
        totalExpenseLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalExpenseLabel.setForeground(Color.RED);
        expPanel.add(totalExpenseLabel);

        JPanel balPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        balPanel.add(new JLabel("Current Balance: "));
        currentBalanceLabel = new JLabel("$0.00");
        currentBalanceLabel.setFont(new Font("Arial", Font.BOLD, 16));
        currentBalanceLabel.setForeground(Color.BLUE);
        balPanel.add(currentBalanceLabel);

        dashboardPanel.add(incPanel);
        dashboardPanel.add(expPanel);
        dashboardPanel.add(balPanel);
        mainPanel.add(dashboardPanel, BorderLayout.NORTH);

        // 2. WEST: Transaction Input Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Transaction Details"));
        formPanel.setPreferredSize(new Dimension(280, 500));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.weightx = 1.0;

        formPanel.add(new JLabel("Title:"), gbc);
        gbc.gridy++;
        titleField = new JTextField(15);
        formPanel.add(titleField, gbc);

        gbc.gridy++;
        formPanel.add(new JLabel("Amount ($):"), gbc);
        gbc.gridy++;
        amountField = new JTextField(15);
        formPanel.add(amountField, gbc);

        gbc.gridy++;
        formPanel.add(new JLabel("Category:"), gbc);
        gbc.gridy++;
        String[] categories = {"Select Category", "Salary", "Freelance", "Food", "Rent", "Utilities", "Entertainment", "Travel", "Other"};
        categoryComboBox = new JComboBox<>(categories);
        formPanel.add(categoryComboBox, gbc);

        gbc.gridy++;
        formPanel.add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        gbc.gridy++;
        dateField = new JTextField(LocalDate.now().format(DATE_FORMATTER), 15);
        formPanel.add(dateField, gbc);

        gbc.gridy++;
        formPanel.add(new JLabel("Type:"), gbc);
        gbc.gridy++;
        typeComboBox = new JComboBox<>(new String[]{"Income", "Expense"});
        formPanel.add(typeComboBox, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(15, 5, 5, 5);
        submitButton = new JButton("Add Transaction");
        submitButton.addActionListener(e -> handleSubmit());
        formPanel.add(submitButton, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(5, 5, 5, 5);
        clearButton = new JButton("Clear Form");
        clearButton.addActionListener(e -> resetForm());
        formPanel.add(clearButton, gbc);

        // Add dummy weight to push everything to the top
        gbc.gridy++;
        gbc.weighty = 1.0;
        formPanel.add(new JLabel(""), gbc);

        mainPanel.add(formPanel, BorderLayout.WEST);

        // 3. CENTER: Table, Search, and Action Buttons
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        // 3a. Search and Filters (North of Center) - Simplified to manual button filter
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Search & Filter"));

        filterPanel.add(new JLabel("Title:"));
        searchField = new JTextField(8);
        filterPanel.add(searchField);

        filterPanel.add(new JLabel("Category:"));
        filterCategoryComboBox = new JComboBox<>(new String[]{"All", "Salary", "Freelance", "Food", "Rent", "Utilities", "Entertainment", "Travel", "Other"});
        filterPanel.add(filterCategoryComboBox);

        filterPanel.add(new JLabel("Type:"));
        filterTypeComboBox = new JComboBox<>(new String[]{"All", "Income", "Expense"});
        filterPanel.add(filterTypeComboBox);

        filterPanel.add(new JLabel("Date:"));
        filterDateField = new JTextField(8);
        filterPanel.add(filterDateField);

        JButton filterBtn = new JButton("Filter");
        filterBtn.addActionListener(e -> performSearchAndFilter());
        filterPanel.add(filterBtn);

        JButton resetFiltersBtn = new JButton("Reset");
        resetFiltersBtn.addActionListener(e -> resetFilters());
        filterPanel.add(resetFiltersBtn);

        centerPanel.add(filterPanel, BorderLayout.NORTH);

        // 3b. Transactions Table (Center of Center)
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Title", "Amount", "Category", "Date", "Type"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only cells
            }
        };
        transactionsTable = new JTable(tableModel);
        transactionsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(transactionsTable);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        // 3c. Action Buttons (South of Center) - Strictly Edit Selected and Delete Selected
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));

        JButton editButton = new JButton("Edit Selected");
        editButton.addActionListener(e -> handleEditStart());
        buttonPanel.add(editButton);

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> handleDelete());
        buttonPanel.add(deleteButton);

        centerPanel.add(buttonPanel, BorderLayout.SOUTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    // ==========================================
    // LOGIC & EVENTS
    // ==========================================

    private void refreshUI() {
        // Refresh Table
        populateTable(service.getTransactions());

        // Refresh Summary Labels
        double totalInc = service.getTotalIncome();
        double totalExp = service.getTotalExpenses();
        double balance = service.getCurrentBalance();

        totalIncomeLabel.setText(String.format("$%.2f", totalInc));
        totalExpenseLabel.setText(String.format("$%.2f", totalExp));
        currentBalanceLabel.setText(String.format("$%.2f", balance));

        if (balance < 0) {
            currentBalanceLabel.setForeground(Color.RED);
        } else {
            currentBalanceLabel.setForeground(Color.BLUE);
        }
    }

    private void populateTable(List<Transaction> list) {
        tableModel.setRowCount(0);
        for (Transaction t : list) {
            tableModel.addRow(new Object[]{
                    t.getId(),
                    t.getTitle(),
                    t.getAmount(),
                    t.getCategory(),
                    t.getDate(),
                    t.getType()
            });
        }
    }

    /**
     * Executes filters based on values when "Filter" button is clicked.
     */
    private void performSearchAndFilter() {
        String title = searchField.getText().trim();
        String cat = (String) filterCategoryComboBox.getSelectedItem();
        String type = (String) filterTypeComboBox.getSelectedItem();
        String dateTxt = filterDateField.getText().trim();
        LocalDate filterDate = null;

        if (!dateTxt.isEmpty()) {
            try {
                filterDate = LocalDate.parse(dateTxt, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this, 
                        "Invalid date format in filter! Use YYYY-MM-DD (e.g. 2026-06-08).", 
                        "Filter Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        List<Transaction> filtered = service.searchAndFilter(title, cat, type, filterDate);
        populateTable(filtered);
    }

    private void resetFilters() {
        searchField.setText("");
        filterCategoryComboBox.setSelectedIndex(0);
        filterTypeComboBox.setSelectedIndex(0);
        filterDateField.setText("");
        populateTable(service.getTransactions());
    }

    private void handleSubmit() {
        String title = titleField.getText().trim();
        String amountText = amountField.getText().trim();
        String category = (String) categoryComboBox.getSelectedItem();
        String dateText = dateField.getText().trim();
        String type = (String) typeComboBox.getSelectedItem();

        try {
            // Check for empty fields
            if (title.isEmpty() || amountText.isEmpty() || category.equalsIgnoreCase("Select Category") || dateText.isEmpty()) {
                throw new EmptyFieldException("Please fill in all transaction form fields!");
            }

            // Parse and check amount
            double amount;
            try {
                amount = Double.parseDouble(amountText);
            } catch (NumberFormatException e) {
                throw new InvalidAmountException("Please enter a valid numeric value for the Amount field!");
            }

            if (amount <= 0) {
                throw new InvalidAmountException("Transaction amount must be a positive number greater than zero!");
            }

            // Parse date
            LocalDate date;
            try {
                date = LocalDate.parse(dateText, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid date format! Use YYYY-MM-DD (e.g. 2026-06-08).");
            }

            if (isEditMode) {
                service.editTransaction(editingTransactionId, title, amount, category, date, type);
                JOptionPane.showMessageDialog(this, "Transaction updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                service.addTransaction(title, amount, category, date, type);
                JOptionPane.showMessageDialog(this, "Transaction added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }

            refreshUI();
            resetForm();

        } catch (EmptyFieldException | InvalidAmountException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Input Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Unexpected error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleEditStart() {
        int selectedRow = transactionsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a row from the table to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = transactionsTable.convertRowIndexToModel(selectedRow);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);

        Transaction t = service.getTransactionById(id);
        if (t == null) return;

        titleField.setText(t.getTitle());
        amountField.setText(String.valueOf(t.getAmount()));
        categoryComboBox.setSelectedItem(t.getCategory());
        dateField.setText(t.getDate().format(DATE_FORMATTER));
        typeComboBox.setSelectedItem(t.getType());

        isEditMode = true;
        editingTransactionId = id;
        submitButton.setText("Update Transaction");
        clearButton.setText("Cancel Edit");
    }

    private void handleDelete() {
        int selectedRow = transactionsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a row from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = transactionsTable.convertRowIndexToModel(selectedRow);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        String title = (String) tableModel.getValueAt(modelRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to delete transaction:\n\"" + title + "\"?", 
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (service.deleteTransaction(id)) {
                refreshUI();
                resetForm();
                JOptionPane.showMessageDialog(this, "Transaction deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private void resetForm() {
        titleField.setText("");
        amountField.setText("");
        categoryComboBox.setSelectedIndex(0);
        dateField.setText(LocalDate.now().format(DATE_FORMATTER));
        typeComboBox.setSelectedIndex(0);

        isEditMode = false;
        editingTransactionId = -1;
        submitButton.setText("Add Transaction");
        clearButton.setText("Clear Form");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new ExpenseTrackerGUI().setVisible(true);
        });
    }
}
