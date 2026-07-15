package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
 
public class JdbcExample {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/testdb";
        String user = "postgres";
        String pass = "postgres";
 
        try (Connection conn = DriverManager.getConnection(url, user, pass);
             Statement stmt = conn.createStatement()) {
            
            System.out.println("Successfully connected using JDBC DriverManager!");

            // 1. Setup Schema (Drop table if exists, then create new table)
            try {
                stmt.executeUpdate("DROP TABLE IF EXISTS users");
                System.out.println("Dropped existing users table.");
            } catch (SQLException e) {
                // Table did not exist, ignore
            }
            
            stmt.executeUpdate("CREATE TABLE users (id SERIAL PRIMARY KEY, name VARCHAR(50))");
            System.out.println("users table created successfully.");

            // --- CRUD OPERATIONS ---

            // A. CREATE: Insert a user
            String sqlInsert = "INSERT INTO users (name) VALUES (?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(sqlInsert)) {
                insertStmt.setString(1, "Alice");
                insertStmt.executeUpdate();
                System.out.println("[CREATE] Inserted user Alice.");
            }

            // B. READ: Query the user
            String sqlSelect = "SELECT * FROM users WHERE name = ?";
            try (PreparedStatement selectStmt = conn.prepareStatement(sqlSelect)) {
                selectStmt.setString(1, "Alice");
                try (ResultSet rs = selectStmt.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("[READ] Retrieved User: ID=" + rs.getInt("id") +
                                           ", Name=" + rs.getString("name"));
                    }
                }
            }

            // C. UPDATE: Update the user's name
            String sqlUpdate = "UPDATE users SET name = ? WHERE name = ?";
            try (PreparedStatement updateStmt = conn.prepareStatement(sqlUpdate)) {
                updateStmt.setString(1, "Alice Cooper");
                updateStmt.setString(2, "Alice");
                updateStmt.executeUpdate();
                System.out.println("[UPDATE] Alice's name updated to Alice Cooper.");
            }

            // Verify Update
            try (PreparedStatement selectStmt = conn.prepareStatement(sqlSelect)) {
                selectStmt.setString(1, "Alice Cooper");
                try (ResultSet rs = selectStmt.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("[READ-VERIFY] After Update: Name=" + rs.getString("name"));
                    }
                }
            }

            // D. DELETE: Remove the user
            String sqlDelete = "DELETE FROM users WHERE name = ?";
            try (PreparedStatement deleteStmt = conn.prepareStatement(sqlDelete)) {
                deleteStmt.setString(1, "Alice Cooper");
                deleteStmt.executeUpdate();
                System.out.println("[DELETE] Alice Cooper deleted from users table.");
            }

            // Clean up table
            stmt.executeUpdate("DROP TABLE IF EXISTS users");
            System.out.println("Cleaned up: users table dropped.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}