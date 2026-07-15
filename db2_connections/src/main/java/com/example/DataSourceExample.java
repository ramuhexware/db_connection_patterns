package com.example;
 
import com.ibm.db2.jcc.DB2SimpleDataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
 
public class DataSourceExample {
    public static void main(String[] args) {
        DB2SimpleDataSource dataSource = new DB2SimpleDataSource();
        dataSource.setServerName("localhost");
        dataSource.setPortNumber(50000);
        dataSource.setDatabaseName("MYDB");
        dataSource.setUser("db2user");
        dataSource.setPassword("password123");
 
        Connection conn = null;
        Statement stmt = null;
        
        try {
            // 1. Establish Connection using DataSource
            conn = dataSource.getConnection();
            System.out.println("Successfully connected using DataSource!");
            
            // 2. Setup Schema (Drop table if exists, then create new table)
            stmt = conn.createStatement();
            try {
                stmt.executeUpdate("DROP TABLE USERS");
                System.out.println("Dropped existing USERS table.");
            } catch (SQLException e) {
                // Table did not exist, ignore
            }
            
            stmt.executeUpdate("CREATE TABLE USERS (ID INT PRIMARY KEY, NAME VARCHAR(50), EMAIL VARCHAR(50))");
            System.out.println("USERS table created successfully.");

            // --- CRUD OPERATIONS ---

            // A. CREATE: Insert a new user
            String sqlInsert = "INSERT INTO USERS (ID, NAME, EMAIL) VALUES (?, ?, ?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(sqlInsert)) {
                insertStmt.setInt(1, 2);
                insertStmt.setString(2, "Bob");
                insertStmt.setString(3, "bob@example.com");
                insertStmt.executeUpdate();
                System.out.println("[CREATE] Inserted user Bob.");
            }

            // B. READ: Retrieve the user
            String sqlSelect = "SELECT * FROM USERS WHERE ID = ?";
            try (PreparedStatement selectStmt = conn.prepareStatement(sqlSelect)) {
                selectStmt.setInt(1, 2);
                try (ResultSet rs = selectStmt.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("[READ] Retrieved User: ID=" + rs.getInt("ID") +
                                           ", Name=" + rs.getString("NAME") +
                                           ", Email=" + rs.getString("EMAIL"));
                    }
                }
            }

            // C. UPDATE: Modify user's email
            String sqlUpdate = "UPDATE USERS SET EMAIL = ? WHERE ID = ?";
            try (PreparedStatement updateStmt = conn.prepareStatement(sqlUpdate)) {
                updateStmt.setString(1, "bob.new@example.com");
                updateStmt.setInt(2, 2);
                updateStmt.executeUpdate();
                System.out.println("[UPDATE] Bob's email updated.");
            }

            // Verify Update
            try (PreparedStatement selectStmt = conn.prepareStatement(sqlSelect)) {
                selectStmt.setInt(1, 2);
                try (ResultSet rs = selectStmt.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("[READ-VERIFY] After Update: Email=" + rs.getString("EMAIL"));
                    }
                }
            }

            // D. DELETE: Remove user
            String sqlDelete = "DELETE FROM USERS WHERE ID = ?";
            try (PreparedStatement deleteStmt = conn.prepareStatement(sqlDelete)) {
                deleteStmt.setInt(1, 2);
                deleteStmt.executeUpdate();
                System.out.println("[DELETE] Bob deleted from USERS table.");
            }

            // Clean up table
            stmt.executeUpdate("DROP TABLE USERS");
            System.out.println("Cleaned up: USERS table dropped.");

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
