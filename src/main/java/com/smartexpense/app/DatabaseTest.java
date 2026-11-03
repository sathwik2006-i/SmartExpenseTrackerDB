
package com.smartexpense.app;

import com.smartexpense.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseTest {

    public static void main(String[] args) {

        try (Connection connection =
                 DatabaseConnection.getConnection()) {

            System.out.println("MySQL Connection Successful!");
            System.out.println("Database: " +
                connection.getCatalog());

            Statement statement = connection.createStatement();

            ResultSet rs = statement.executeQuery("SHOW FULL TABLES");

            System.out.println("\nDatabase Objects:");

            while (rs.next()) {
                System.out.println(
                    rs.getString(1) + " - " + rs.getString(2)
                );
            }

            rs.close();
            statement.close();

        } catch (Exception e) {
            System.out.println("Connection Failed!");
            e.printStackTrace();
        }
    }
}
