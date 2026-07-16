package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Pattern 1: Pure Java JDBC (The Foundation)
 * This class demonstrates the low-level JDBC API to connect, query, and perform CRUD operations
 * against an Oracle Database using standard Java DriverManager.
 */
public class PureJdbcExample {

    public static void main(String[] args) {
        // Default Oracle Connection configurations (can be overridden by environment variables)
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@localhost:1521/ORCL");
        String user = System.getenv().getOrDefault("DB_USER", "system");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "oracle_password");

        System.out.println("=== Starting Pattern 1: Pure Java JDBC Demo ===");
        System.out.println("Connecting to: " + url + " as user: " + user);

        // Try-with-resources automatically closes Connection and Statement
        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {

            System.out.println("Successfully connected to Oracle Database using DriverManager!");

            // 1. Schema Setup: Drop the table if it already exists
            System.out.println("\n--- 1. Schema Setup ---");
            try {
                stmt.executeUpdate("DROP TABLE employees");
                System.out.println("Dropped existing 'employees' table.");
            } catch (SQLException e) {
                // Table did not exist, safe to ignore code 942 (table or view does not exist)
                if (e.getErrorCode() == 942) {
                    System.out.println("Table 'employees' did not exist. Creating new...");
                } else {
                    System.out.println("Warning dropping table: " + e.getMessage());
                }
            }

            // Create Table (Oracle SQL syntax: NUMBER instead of SERIAL, VARCHAR2 instead of VARCHAR)
            String createTableSql = "CREATE TABLE employees (" +
                    "id NUMBER PRIMARY KEY, " +
                    "name VARCHAR2(100) NOT NULL, " +
                    "email VARCHAR2(100) UNIQUE, " +
                    "salary NUMBER" +
                    ")";
            stmt.executeUpdate(createTableSql);
            System.out.println("Table 'employees' created successfully.");

            // --- 2. CRUD OPERATIONS ---

            // A. CREATE: Insert a new employee
            System.out.println("\n--- 2. CRUD: [CREATE] ---");
            String insertSql = "INSERT INTO employees (id, name, email, salary) VALUES (?, ?, ?, ?)";
            try (PreparedStatement psInsert = conn.prepareStatement(insertSql)) {
                psInsert.setLong(1, 101L);
                psInsert.setString(2, "John Doe");
                psInsert.setString(3, "john.doe@example.com");
                psInsert.setDouble(4, 75000.0);
                
                int rowsInserted = psInsert.executeUpdate();
                System.out.println("Inserted " + rowsInserted + " employee record(s).");
            }

            // B. READ: Retrieve the employee
            System.out.println("\n--- 3. CRUD: [READ] ---");
            String selectSql = "SELECT id, name, email, salary FROM employees WHERE id = ?";
            try (PreparedStatement psSelect = conn.prepareStatement(selectSql)) {
                psSelect.setLong(1, 101L);
                try (ResultSet rs = psSelect.executeQuery()) {
                    if (rs.next()) {
                        long id = rs.getLong("id");
                        String name = rs.getString("name");
                        String email = rs.getString("email");
                        double salary = rs.getDouble("salary");
                        System.out.println("Retrieved Employee -> ID: " + id + ", Name: " + name + 
                                           ", Email: " + email + ", Salary: $" + salary);
                    } else {
                        System.out.println("Employee with ID 101 not found.");
                    }
                }
            }

            // C. UPDATE: Modify employee's salary and email
            System.out.println("\n--- 4. CRUD: [UPDATE] ---");
            String updateSql = "UPDATE employees SET salary = ?, email = ? WHERE id = ?";
            try (PreparedStatement psUpdate = conn.prepareStatement(updateSql)) {
                psUpdate.setDouble(1, 85000.0);
                psUpdate.setString(2, "john.doe.updated@example.com");
                psUpdate.setLong(3, 101L);
                
                int rowsUpdated = psUpdate.executeUpdate();
                System.out.println("Updated " + rowsUpdated + " employee record(s).");
            }

            // Verify Update
            try (PreparedStatement psSelect = conn.prepareStatement(selectSql)) {
                psSelect.setLong(1, 101L);
                try (ResultSet rs = psSelect.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("Verified Update -> Email: " + rs.getString("email") + 
                                           ", Salary: $" + rs.getDouble("salary"));
                    }
                }
            }

            // D. DELETE: Remove employee record
            System.out.println("\n--- 5. CRUD: [DELETE] ---");
            String deleteSql = "DELETE FROM employees WHERE id = ?";
            try (PreparedStatement psDelete = conn.prepareStatement(deleteSql)) {
                psDelete.setLong(1, 101L);
                int rowsDeleted = psDelete.executeUpdate();
                System.out.println("Deleted " + rowsDeleted + " employee record(s).");
            }

            // Clean up: drop table after operations
            System.out.println("\n--- 6. Cleanup Schema ---");
            stmt.executeUpdate("DROP TABLE employees");
            System.out.println("Cleaned up: 'employees' table dropped successfully.");

        } catch (SQLException e) {
            System.err.println("JDBC database error: " + e.getMessage());
            System.err.println("SQLState: " + e.getSQLState());
            System.err.println("Vendor Error Code: " + e.getErrorCode());
            e.printStackTrace();
        }
    }
}
