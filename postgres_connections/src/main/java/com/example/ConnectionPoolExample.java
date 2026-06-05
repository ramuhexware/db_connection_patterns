package com.example;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class ConnectionPoolExample {
    public static void main(String[] args) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:postgresql://localhost:5432/testdb");
        config.setUsername("postgres");
        config.setPassword("postgres");
        
        try (HikariDataSource ds = new HikariDataSource(config);
             Connection conn = ds.getConnection()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT name FROM users");
            if (rs.next()) System.out.println("Result: " + rs.getString(1));
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
