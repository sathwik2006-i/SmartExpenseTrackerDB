package com.smartexpense.ui;

import com.smartexpense.dao.BudgetDao;
import com.smartexpense.dao.ExpenseDao;
import com.smartexpense.model.*;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.Locale;

public class DashboardFrame extends JFrame {
    private final int userId;
    private final String userName;
    private final ExpenseDao expenseDao = new ExpenseDao();
    private final BudgetDao budgetDao = new BudgetDao();
    private final NumberFormat money = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

    private final DefaultTableModel transactionModel = new DefaultTableModel(
            new Object[]{"ID", "Category", "Amount", "Type", "Date", "Description"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable transactionTable = new JTable(transactionModel);
    private final DefaultTableModel budgetModel = new DefaultTableModel(
            new Object[]{"ID", "Category", "Month", "Budget", "Spent", "Remaining"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable budgetTable = new JTable(budgetModel);
    private final JLabel incomeValue = new JLabel("â‚¹0.00");
    private final JLabel expenseValue = new JLabel("â‚¹0.00");
    private final JLabel balanceValue = new JLabel("â‚¹0.00");
    private JPanel pieHolder;
    private JPanel barHolder;
    private List<TransactionEntry> transactions = List.of();
    private List<BudgetEntry> budgets = List.of();

    public DashboardFrame(int userId, String userName) {
        this.userId = userId;
        this.userName = userName;
        setTitle("Smart Expense Tracker | " + userName);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 680));
        setSize(1180, 760);
        setLocationRelativeTo(null);
        buildInterface();
        refreshAll();
    }

    private void buildInterface() {
        getContentPane().setBackground(new Color(245, 247, 250));
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(25, 38, 62));
        header.setBorder(new EmptyBorder(18, 24, 18, 24));
        JLabel title = new JLabel("SMART EXPENSE TRACKER");
        title.setForeground(Color.WHITE); title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        JLabel welcome = new JLabel("Welcome, " + userName);
        welcome.setForeground(new Color(220, 228, 240)); welcome.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        header.add(title, BorderLayout.WEST); header.add(welcome, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.addTab("Dashboard", buildDashboardTab());
        tabs.addTab("Transactions", buildTransactionsTab());
        tabs.addTab("Budgets", buildBudgetsTab());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildDashboardTab() {
        JPanel page = new JPanel(new BorderLayout(14, 14));
        page.setBorder(new EmptyBorder(18, 18, 18, 18));
        page.setBackground(new Color(245, 247, 250));
        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 0));
        cards.setOpaque(false);
        cards.add(summaryCard("TOTAL INCOME", incomeValue, new Color(22, 125, 92)));
        cards.add(summaryCard("TOTAL EXPENSES", expenseValue, new Color(185, 75, 75)));
        cards.add(summaryCard("CURRENT BALANCE", balanceValue, new Color(45, 91, 160)));
        page.add(cards, BorderLayout.NORTH);

        JPanel charts = new JPanel(new GridLayout(1, 2, 14, 0));
        charts.setOpaque(false);
        pieHolder = chartHolder(); barHolder = chartHolder();
        charts.add(pieHolder); charts.add(barHolder);
        page.add(charts, BorderLayout.CENTER);

        JButton refresh = new JButton("Refresh dashboard");
        refresh.addActionListener(e -> refreshAll());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT)); bottom.setOpaque(false); bottom.add(refresh);
        page.add(bottom, BorderLayout.SOUTH);
        return page;
    }

    private JPanel summaryCard(String heading, JLabel value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(8, 12));
        card.setBackground(Color.WHITE); card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, accent), new EmptyBorder(18, 18, 18, 18)));
        JLabel label = new JLabel(heading); label.setForeground(new Color(100, 110, 125));
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        value.setForeground(accent); value.setFont(new Font("Segoe UI", Font.BOLD, 25));
        card.add(label, BorderLayout.NORTH); card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JPanel chartHolder() {
        JPanel p = new JPanel(new BorderLayout()); p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(8, 8, 8, 8)); return p;
    }

    private JPanel buildTransactionsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10)); panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        transactionTable.setRowHeight(27); transactionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(transactionTable), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add transaction"); JButton edit = new JButton("Edit selected");
        JButton delete = new JButton("Delete selected"); JButton refresh = new JButton("Refresh");
        add.addActionListener(e -> showTransactionDialog(null));
        edit.addActionListener(e -> { TransactionEntry t = selectedTransaction(); if (t != null) showTransactionDialog(t); });
        delete.addActionListener(e -> deleteSelectedTransaction()); refresh.addActionListener(e -> loadTransactions());
        buttons.add(add); buttons.add(edit); buttons.add(delete); buttons.add(refresh);
        panel.add(buttons, BorderLayout.NORTH); return panel;
    }

    private JPanel buildBudgetsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10)); panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        budgetTable.setRowHeight(27); budgetTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(budgetTable), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add budget"); JButton edit = new JButton("Edit selected");
        JButton delete = new JButton("Delete selected"); JButton refresh = new JButton("Refresh");
        add.addActionListener(e -> showBudgetDialog(null));
        edit.addActionListener(e -> { BudgetEntry b = selectedBudget(); if (b != null) showBudgetDialog(b); });
        delete.addActionListener(e -> deleteSelectedBudget()); refresh.addActionListener(e -> loadBudgets());
        buttons.add(add); buttons.add(edit); buttons.add(delete); buttons.add(refresh);
        panel.add(buttons, BorderLayout.NORTH); return panel;
    }

    private void refreshAll() { refreshSummary(); loadTransactions(); loadBudgets(); refreshCharts(); }

    private void refreshSummary() {
        try {
            DashboardSummary s = expenseDao.getSummary(userId);
            incomeValue.setText(money.format(s.income())); expenseValue.setText(money.format(s.expenses()));
            balanceValue.setText(money.format(s.balance()));
        } catch (Exception ex) { showError(ex); }
    }

    private void loadTransactions() {
        try {
            transactions = expenseDao.findTransactions(userId); transactionModel.setRowCount(0);
            for (TransactionEntry t : transactions) transactionModel.addRow(new Object[]{t.id(), t.categoryName(),
                    money.format(t.amount()), t.type(), t.date(), t.description()});
        } catch (Exception ex) { showError(ex); }
    }

    private void loadBudgets() {
        try {
            budgets = budgetDao.findBudgets(userId); budgetModel.setRowCount(0);
            for (BudgetEntry b : budgets) budgetModel.addRow(new Object[]{b.id(), b.categoryName(), b.month(),
                    money.format(b.budgetAmount()), money.format(b.spent()), money.format(b.budgetAmount().subtract(b.spent()))});
        } catch (Exception ex) { showError(ex); }
    }

    private void refreshCharts() {
        if (pieHolder == null || barHolder == null) return;
        try {
            DefaultPieDataset<String> pie = new DefaultPieDataset<>();
            for (CategorySpending item : expenseDao.getCategorySpending(userId)) pie.setValue(item.category(), item.amount());
            pieHolder.removeAll();
            if (pie.getItemCount() == 0) pieHolder.add(new JLabel("No expense data available yet.", SwingConstants.CENTER));
            else pieHolder.add(new ChartPanel(ChartFactory.createPieChart("Expenses by Category", pie, true, true, false)));

            DefaultCategoryDataset bar = new DefaultCategoryDataset();
            for (MonthSpending item : expenseDao.getMonthlySpending(userId)) bar.addValue(item.amount(), "Expenses", item.month());
            barHolder.removeAll();
            if (bar.getColumnCount() == 0) barHolder.add(new JLabel("No monthly expense data available yet.", SwingConstants.CENTER));
            else barHolder.add(new ChartPanel(ChartFactory.createBarChart("Monthly Spending", "Month", "Amount (â‚¹)", bar)));
            pieHolder.revalidate(); pieHolder.repaint(); barHolder.revalidate(); barHolder.repaint();
        } catch (Exception ex) { showError(ex); }
    }

    private TransactionEntry selectedTransaction() {
        int row = transactionTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a transaction first."); return null; }
        int id = (int) transactionModel.getValueAt(row, 0);
        return transactions.stream().filter(t -> t.id() == id).findFirst().orElse(null);
    }

    private void showTransactionDialog(TransactionEntry existing) {
        try {
            List<Category> categories = expenseDao.findCategories();
            if (categories.isEmpty()) { JOptionPane.showMessageDialog(this, "Add categories in MySQL first."); return; }
            JComboBox<Category> category = new JComboBox<>(categories.toArray(Category[]::new));
            JTextField amount = new JTextField(existing == null ? "" : existing.amount().toPlainString(), 14);
            JComboBox<String> type = new JComboBox<>(new String[]{"Expense", "Income"});
            JTextField date = new JTextField(existing == null ? LocalDate.now().toString() : existing.date().toString(), 14);
            JTextField description = new JTextField(existing == null ? "" : existing.description(), 18);
            if (existing != null) {
                for (int i = 0; i < categories.size(); i++) if (categories.get(i).id() == existing.categoryId()) category.setSelectedIndex(i);
                type.setSelectedItem(existing.type());
            }
            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
            form.add(new JLabel("Category")); form.add(category); form.add(new JLabel("Amount (â‚¹)")); form.add(amount);
            form.add(new JLabel("Type")); form.add(type); form.add(new JLabel("Date (YYYY-MM-DD)")); form.add(date);
            form.add(new JLabel("Description")); form.add(description);
            int result = JOptionPane.showConfirmDialog(this, form, existing == null ? "Add Transaction" : "Edit Transaction",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;
            BigDecimal value = new BigDecimal(amount.getText().trim());
            if (value.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Amount must be greater than zero.");
            LocalDate parsedDate = LocalDate.parse(date.getText().trim());
            Category selected = (Category) category.getSelectedItem();
            if (selected == null) throw new IllegalArgumentException("Select a category.");
            if (existing == null) expenseDao.insertTransaction(userId, selected.id(), value, (String) type.getSelectedItem(), parsedDate, description.getText().trim());
            else expenseDao.updateTransaction(existing.id(), userId, selected.id(), value, (String) type.getSelectedItem(), parsedDate, description.getText().trim());
            refreshAll();
        } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Enter a valid amount.", "Input error", JOptionPane.WARNING_MESSAGE); }
        catch (Exception ex) { showError(ex); }
    }

    private void deleteSelectedTransaction() {
        TransactionEntry t = selectedTransaction(); if (t == null) return;
        if (JOptionPane.showConfirmDialog(this, "Delete transaction #" + t.id() + "?", "Confirm delete", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try { expenseDao.deleteTransaction(t.id(), userId); refreshAll(); } catch (Exception ex) { showError(ex); }
        }
    }

    private BudgetEntry selectedBudget() {
        int row = budgetTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a budget first."); return null; }
        int id = (int) budgetModel.getValueAt(row, 0);
        return budgets.stream().filter(b -> b.id() == id).findFirst().orElse(null);
    }

    private void showBudgetDialog(BudgetEntry existing) {
        try {
            List<Category> categories = expenseDao.findCategories();
            if (categories.isEmpty()) { JOptionPane.showMessageDialog(this, "Add categories in MySQL first."); return; }
            JComboBox<Category> category = new JComboBox<>(categories.toArray(Category[]::new));
            JTextField amount = new JTextField(existing == null ? "" : existing.budgetAmount().toPlainString(), 14);
            String[] months = java.util.Arrays.stream(Month.values()).map(Month::name).toArray(String[]::new);
            JComboBox<String> month = new JComboBox<>(months);
            if (existing != null) {
                for (int i = 0; i < categories.size(); i++) if (categories.get(i).id() == existing.categoryId()) category.setSelectedIndex(i);
                month.setSelectedItem(existing.month().toUpperCase(Locale.ROOT));
            } else month.setSelectedItem(LocalDate.now().getMonth().name());
            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
            form.add(new JLabel("Category")); form.add(category); form.add(new JLabel("Monthly budget (â‚¹)")); form.add(amount);
            form.add(new JLabel("Month")); form.add(month);
            int result = JOptionPane.showConfirmDialog(this, form, existing == null ? "Add Budget" : "Edit Budget",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;
            BigDecimal value = new BigDecimal(amount.getText().trim());
            if (value.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Budget must be greater than zero.");
            Category selected = (Category) category.getSelectedItem();
            if (existing == null) budgetDao.insertBudget(userId, selected.id(), value, (String) month.getSelectedItem());
            else budgetDao.updateBudget(existing.id(), userId, selected.id(), value, (String) month.getSelectedItem());
            loadBudgets();
        } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Enter a valid budget amount.", "Input error", JOptionPane.WARNING_MESSAGE); }
        catch (Exception ex) { showError(ex); }
    }

    private void deleteSelectedBudget() {
        BudgetEntry b = selectedBudget(); if (b == null) return;
        if (JOptionPane.showConfirmDialog(this, "Delete this budget?", "Confirm delete", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try { budgetDao.deleteBudget(b.id(), userId); loadBudgets(); } catch (Exception ex) { showError(ex); }
        }
    }

    private void showError(Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Smart Expense Tracker", JOptionPane.ERROR_MESSAGE);
    }
}