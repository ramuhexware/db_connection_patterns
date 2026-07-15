package com.example;
 
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
 
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
 
public class ConnectionPoolExample {
    public static void main(String[] args) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:postgresql://localhost:5432/testdb");
        config.setUsername("postgres");
        config.setPassword("postgres");
        
        try (HikariDataSource ds = new HikariDataSource(config);
             Connection conn = ds.getConnection();
             Statement stmt = conn.createStatement()) {
            
            System.out.println("Successfully connected using HikariCP Connection Pool!");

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
                insertStmt.setString(1, "Bob");
                insertStmt.executeUpdate();
                System.out.println("[CREATE] Inserted user Bob.");
            }

            // B. READ: Query the user
            String sqlSelect = "SELECT * FROM users WHERE name = ?";
            try (PreparedStatement selectStmt = conn.prepareStatement(sqlSelect)) {
                selectStmt.setString(1, "Bob");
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
                updateStmt.setString(1, "Bob Marley");
                updateStmt.setString(2, "Bob");
                updateStmt.executeUpdate();
                System.out.println("[UPDATE] Bob's name updated to Bob Marley.");
            }

            // Verify Update
            try (PreparedStatement selectStmt = conn.prepareStatement(sqlSelect)) {
                selectStmt.setString(1, "Bob Marley");
                try (ResultSet rs = selectStmt.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("[READ-VERIFY] After Update: Name=" + rs.getString("name"));
                    }
                }
            }

            // D. DELETE: Remove the user
            String sqlDelete = "DELETE FROM users WHERE name = ?";
            try (PreparedStatement deleteStmt = conn.prepareStatement(sqlDelete)) {
                deleteStmt.setString(1, "Bob Marley");
                deleteStmt.executeUpdate();
                System.out.println("[DELETE] Bob Marley deleted from users table.");
            }

            // Clean up table
            stmt.executeUpdate("DROP TABLE IF EXISTS users");
            System.out.println("Cleaned up: users table dropped.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
