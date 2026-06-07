package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class Db2Connect {
    public static void main(String[] args) {
        // Connection details
        String url = "jdbc:db2://localhost:50000/testdb";
        String user = "db2inst1";
        String password = "password";

        try {
            // 1. Establish Connection
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("Connected to DB2 successfully!");

            // 2. Create a Table
            Statement stmt = conn.createStatement();
            String sqlCreate = "CREATE TABLE EMPLOYEES (ID INT PRIMARY KEY, NAME VARCHAR(50))";
            stmt.executeUpdate(sqlCreate);
            System.out.println("Table created.");

            // 3. Insert Data
            String sqlInsert = "INSERT INTO EMPLOYEES VALUES (2, 'John Doe2')";
            stmt.executeUpdate(sqlInsert);

            // 4. Query Data
            ResultSet rs = stmt.executeQuery("SELECT * FROM EMPLOYEES");
            while (rs.next()) {
                System.out.println("User ID: " + rs.getInt("ID") + ", Name: " + rs.getString("NAME"));
            }

            // 5. Close
            rs.close();
            stmt.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}