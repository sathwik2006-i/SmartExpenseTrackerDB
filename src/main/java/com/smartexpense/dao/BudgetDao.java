package com.smartexpense.dao;

import com.smartexpense.config.DatabaseConnection;
import com.smartexpense.model.BudgetEntry;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BudgetDao {
    public List<BudgetEntry> findBudgets(int userId) throws SQLException {
        List<BudgetEntry> items = new ArrayList<>();
        String sql = "SELECT b.budget_id,b.category_id,c.category_name,b.budget_amount,b.month_name, " +
                "COALESCE((SELECT SUM(t.amount) FROM Transactions t WHERE t.user_id=b.user_id " +
                "AND t.category_id=b.category_id AND t.transaction_type='Expense' " +
                "AND MONTHNAME(t.date)=b.month_name AND YEAR(t.date)=YEAR(CURDATE())),0) spent " +
                "FROM Budgets b JOIN Categories c ON c.category_id=b.category_id " +
                "WHERE b.user_id=? ORDER BY b.month_name,c.category_name";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) items.add(new BudgetEntry(rs.getInt("budget_id"),
                        rs.getInt("category_id"), rs.getString("category_name"),
                        rs.getBigDecimal("budget_amount"), rs.getBigDecimal("spent"),
                        rs.getString("month_name")));
            }
        }
        return items;
    }

    public void insertBudget(int userId, int categoryId, BigDecimal amount, String month) throws SQLException {
        String sql = "INSERT INTO Budgets(user_id,category_id,budget_amount,month_name) VALUES(?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1,userId); ps.setInt(2,categoryId); ps.setBigDecimal(3,amount); ps.setString(4,month);
            ps.executeUpdate();
        }
    }

    public void updateBudget(int id, int userId, int categoryId, BigDecimal amount, String month) throws SQLException {
        String sql = "UPDATE Budgets SET category_id=?,budget_amount=?,month_name=? WHERE budget_id=? AND user_id=?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1,categoryId); ps.setBigDecimal(2,amount); ps.setString(3,month);
            ps.setInt(4,id); ps.setInt(5,userId); ps.executeUpdate();
        }
    }

    public void deleteBudget(int id, int userId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(
                "DELETE FROM Budgets WHERE budget_id=? AND user_id=?")) {
            ps.setInt(1,id); ps.setInt(2,userId); ps.executeUpdate();
        }
    }
}