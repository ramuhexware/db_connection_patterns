package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Db2Connect {
    public static void main(String[] args) {
        // Connection details
        String url = "jdbc:db2://localhost:50000/testdb";
        String user = "db2inst1";
        String password = "password";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {
            
            System.out.println("Connected to DB2 successfully!");

            // 1. Setup Table: Drop if exists, then create new
            try {
                stmt.executeUpdate("DROP TABLE EMPLOYEES");
                System.out.println("Existing EMPLOYEES table dropped.");
            } catch (SQLException e) {
                // Table did not exist, ignore
            }

            stmt.executeUpdate("CREATE TABLE EMPLOYEES (ID INT PRIMARY KEY, NAME VARCHAR(50))");
            System.out.println("Table EMPLOYEES created.");

            // --- CRUD OPERATIONS ---

            // A. CREATE: Insert data
            String sqlInsert = "INSERT INTO EMPLOYEES (ID, NAME) VALUES (?, ?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(sqlInsert)) {
                insertStmt.setInt(1, 2);
                insertStmt.setString(2, "John Doe2");
                insertStmt.executeUpdate();
                System.out.println("[CREATE] Inserted employee John Doe2.");
            }

            // B. READ: Query data
            String sqlSelect = "SELECT * FROM EMPLOYEES WHERE ID = ?";
            try (PreparedStatement selectStmt = conn.prepareStatement(sqlSelect)) {
                selectStmt.setInt(1, 2);
                try (ResultSet rs = selectStmt.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("[READ] Employee found - ID: " + rs.getInt("ID") +
                                           ", Name: " + rs.getString("NAME"));
                    }
                }
            }

            // C. UPDATE: Update data
            String sqlUpdate = "UPDATE EMPLOYEES SET NAME = ? WHERE ID = ?";
            try (PreparedStatement updateStmt = conn.prepareStatement(sqlUpdate)) {
                updateStmt.setString(1, "John Doe Updated");
                updateStmt.setInt(2, 2);
                updateStmt.executeUpdate();
                System.out.println("[UPDATE] Employee ID 2 name updated to John Doe Updated.");
            }

            // Verify update
            try (PreparedStatement selectStmt = conn.prepareStatement(sqlSelect)) {
                selectStmt.setInt(1, 2);
                try (ResultSet rs = selectStmt.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("[READ-VERIFY] After Update - Name: " + rs.getString("NAME"));
                    }
                }
            }

            // D. DELETE: Delete data
            String sqlDelete = "DELETE FROM EMPLOYEES WHERE ID = ?";
            try (PreparedStatement deleteStmt = conn.prepareStatement(sqlDelete)) {
                deleteStmt.setInt(1, 2);
                deleteStmt.executeUpdate();
                System.out.println("[DELETE] Employee ID 2 deleted.");
            }

            // Clean up by dropping the table
            stmt.executeUpdate("DROP TABLE EMPLOYEES");
            System.out.println("Cleaned up: EMPLOYEES table dropped.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}