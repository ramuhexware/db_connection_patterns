package com.example.service;

import oracle.ucp.jdbc.JDBCConnectionPoolStatistics;
import oracle.ucp.jdbc.PoolDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Pattern 4: Oracle UCP with Spring Data (Enterprise Monitoring Service)
 * 
 * Demonstrates how to programmatically interact with the Oracle Universal Connection Pool (UCP)
 * to monitor connection health, active pool sizes, borrow statistics, and perform high-performance operations.
 */
@Service
public class EmployeeUcpService {

    private final PoolDataSource poolDataSource;

    // Inject our custom UCP datasource bean
    public EmployeeUcpService(@Qualifier("dataSource") DataSource dataSource) {
        if (dataSource instanceof PoolDataSource) {
            this.poolDataSource = (PoolDataSource) dataSource;
        } else {
            throw new IllegalArgumentException("Injected DataSource is not an Oracle PoolDataSource. " +
                    "Actual type: " + dataSource.getClass().getName());
        }
    }

    /**
     * Executes a query directly using a connection borrowed from UCP.
     */
    public String checkDatabaseTimeDirectly() {
        String query = "SELECT TO_CHAR(SYSDATE, 'YYYY-MM-DD HH24:MI:SS') FROM DUAL";
        
        // Borrow connection from UCP
        try (Connection conn = poolDataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) {
                return rs.getString(1);
            }
        } catch (SQLException e) {
            return "Error borrowing connection: " + e.getMessage();
        }
        return "No time retrieved";
    }

    /**
     * Retrieves and logs UCP connection pool statistics.
     */
    public void printUcpPoolStatistics() {
        System.out.println("\n--- Oracle UCP Connection Pool Statistics ---");
        try {
            JDBCConnectionPoolStatistics stats = poolDataSource.getStatistics();
            if (stats != null) {
                System.out.println("Available Connections Count   : " + stats.getAvailableConnectionsCount());
                System.out.println("Borrowed Connections Count    : " + stats.getBorrowedConnectionsCount());
                System.out.println("Average Connection Wait Time  : " + stats.getAverageConnectionWaitTime() + " ms");
                System.out.println("Pending Requests Count        : " + stats.getPendingRequestsCount());
                System.out.println("Remaining Pool Capacity Count : " + stats.getRemainingPoolCapacityCount());
            } else {
                System.out.println("No UCP statistics available at this time.");
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch UCP statistics: " + e.getMessage());
        }
    }
}
