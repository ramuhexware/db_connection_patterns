package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DB2Connect {
    public static void main(String[] args) {
        // 1. Connection Details
        String url = "jdbc:db2://localhost:50000/testdb"; // Format: jdbc:db2://host:port/database
        String user = "DB2INST1";
        String password = "password";

        System.out.println("Connecting to DB2...");

        // 2. Establish Connection
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            
            if (conn != null) {
                System.out.println("Connected successfully!");

                // 3. (Optional) Simple Query Example
                String sql = "SELECT CURRENT TIMESTAMP FROM SYSIBM.SYSDUMMY1";
                //String sql = "SELECT nameFROM user";
                try (Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery(sql)) {
                    
                    if (rs.next()) {
                        System.out.println("Server Time: " + rs.getString(1));
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Connection failed!");
            e.printStackTrace();
        }
    }
}
