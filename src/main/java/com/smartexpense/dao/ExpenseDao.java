package com.smartexpense.dao;

import com.smartexpense.config.DatabaseConnection;
import com.smartexpense.model.Category;
import com.smartexpense.model.CategorySpending;
import com.smartexpense.model.DashboardSummary;
import com.smartexpense.model.MonthSpending;
import com.smartexpense.model.TransactionEntry;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExpenseDao {
    public record User(int id, String name) { }

    public User findFirstUser() throws SQLException {
        String sql = "SELECT user_id, name FROM Users ORDER BY user_id LIMIT 1";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return new User(rs.getInt("user_id"), rs.getString("name"));
            return null;
        }
    }

    public List<Category> findCategories() throws SQLException {
        List<Category> items = new ArrayList<>();
        String sql = "SELECT category_id, category_name FROM Categories ORDER BY category_name";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) items.add(new Category(rs.getInt(1), rs.getString(2)));
        }
        return items;
    }

    public List<TransactionEntry> findTransactions(int userId) throws SQLException {
        List<TransactionEntry> items = new ArrayList<>();
        String sql = "SELECT t.transaction_id, t.category_id, c.category_name, t.amount, " +
                "t.transaction_type, t.date, t.description " +
                "FROM Transactions t JOIN Categories c ON c.category_id=t.category_id " +
                "WHERE t.user_id=? ORDER BY t.date DESC, t.transaction_id DESC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date date = rs.getDate("date");
                    items.add(new TransactionEntry(rs.getInt("transaction_id"),
                            rs.getInt("category_id"), rs.getString("category_name"),
                            rs.getBigDecimal("amount"), rs.getString("transaction_type"),
                            date == null ? LocalDate.now() : date.toLocalDate(),
                            rs.getString("description")));
                }
            }
        }
        return items;
    }

    public void insertTransaction(int userId, int categoryId, BigDecimal amount,
                                  String type, LocalDate date, String description) throws SQLException {
        String sql = "INSERT INTO Transactions(user_id, category_id, amount, transaction_type, date, description) " +
                "VALUES(?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId); ps.setInt(2, categoryId); ps.setBigDecimal(3, amount);
            ps.setString(4, type); ps.setDate(5, Date.valueOf(date)); ps.setString(6, description);
            ps.executeUpdate();
        }
    }

    public void updateTransaction(int transactionId, int userId, int categoryId, BigDecimal amount,
                                  String type, LocalDate date, String description) throws SQLException {
        String sql = "UPDATE Transactions SET category_id=?, amount=?, transaction_type=?, date=?, description=? " +
                "WHERE transaction_id=? AND user_id=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, categoryId); ps.setBigDecimal(2, amount); ps.setString(3, type);
            ps.setDate(4, Date.valueOf(date)); ps.setString(5, description);
            ps.setInt(6, transactionId); ps.setInt(7, userId); ps.executeUpdate();
        }
    }

    public void deleteTransaction(int transactionId, int userId) throws SQLException {
        String sql = "DELETE FROM Transactions WHERE transaction_id=? AND user_id=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, transactionId); ps.setInt(2, userId); ps.executeUpdate();
        }
    }

    public DashboardSummary getSummary(int userId) throws SQLException {
        String sql = "SELECT " +
                "COALESCE(SUM(CASE WHEN transaction_type='Income' THEN amount ELSE 0 END),0) income, " +
                "COALESCE(SUM(CASE WHEN transaction_type='Expense' THEN amount ELSE 0 END),0) expenses " +
                "FROM Transactions WHERE user_id=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                BigDecimal income = rs.getBigDecimal("income");
                BigDecimal expenses = rs.getBigDecimal("expenses");
                return new DashboardSummary(income, expenses, income.subtract(expenses));
            }
        }
    }

    public List<CategorySpending> getCategorySpending(int userId) throws SQLException {
        List<CategorySpending> items = new ArrayList<>();
        String sql = "SELECT c.category_name, SUM(t.amount) total FROM Transactions t " +
                "JOIN Categories c ON c.category_id=t.category_id " +
                "WHERE t.user_id=? AND t.transaction_type='Expense' " +
                "GROUP BY c.category_id, c.category_name ORDER BY total DESC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) items.add(new CategorySpending(rs.getString(1), rs.getBigDecimal(2)));
            }
        }
        return items;
    }

    public List<MonthSpending> getMonthlySpending(int userId) throws SQLException {
        List<MonthSpending> items = new ArrayList<>();
        String sql = "SELECT DATE_FORMAT(date,'%Y-%m') month_key, SUM(amount) total " +
                "FROM Transactions WHERE user_id=? AND transaction_type='Expense' " +
                "AND date >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH) " +
                "GROUP BY DATE_FORMAT(date,'%Y-%m') ORDER BY month_key";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) items.add(new MonthSpending(rs.getString(1), rs.getBigDecimal(2)));
            }
        }
        return items;
    }
}