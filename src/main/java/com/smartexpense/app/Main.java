package com.smartexpense.app;

import com.smartexpense.config.DatabaseConnection;
import com.smartexpense.dao.ExpenseDao;
import com.smartexpense.ui.DashboardFrame;

import javax.swing.*;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        try (Connection ignored = DatabaseConnection.getConnection()) {
            ExpenseDao.User user = new ExpenseDao().findFirstUser();
            if (user == null) {
                JOptionPane.showMessageDialog(null,
                        "No user found in the Users table. Insert a user before starting the application.",
                        "Missing user", JOptionPane.WARNING_MESSAGE);
                return;
            }
            SwingUtilities.invokeLater(() -> new DashboardFrame(user.id(), user.name()).setVisible(true));
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Could not connect to MySQL. Check MySQL is running and DB_USER / DB_PASSWORD are set.\n\n" + ex.getMessage(),
                    "Database connection error", JOptionPane.ERROR_MESSAGE);
        }
    }
}