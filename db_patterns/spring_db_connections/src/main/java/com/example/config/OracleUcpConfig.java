package com.example.config;

import oracle.ucp.jdbc.PoolDataSource;
import oracle.ucp.jdbc.PoolDataSourceFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.sql.SQLException;

/**
 * Pattern 4: Oracle UCP with Spring Data (Enterprise Configuration)
 * 
 * This class configures the Oracle Universal Connection Pool (UCP) as the default DataSource
 * for the application. UCP is a high-performance, feature-rich connection pool designed 
 * specifically for Oracle Database features like Fast Connection Failover (FCF), 
 * Runtime Connection Load Balancing, and Connection Labeling.
 */
@Configuration
@EnableTransactionManagement
public class OracleUcpConfig {

    @Value("${oracle.db.url}")
    private String dbUrl;

    @Value("${oracle.db.username}")
    private String dbUsername;

    @Value("${oracle.db.password}")
    private String dbPassword;

    @Primary
    @Bean(name = "dataSource")
    public DataSource dataSource() throws SQLException {
        System.out.println("Configuring Oracle Universal Connection Pool (UCP) DataSource...");

        // Create UCP PoolDataSource instance
        PoolDataSource poolDataSource = PoolDataSourceFactory.getPoolDataSource();

        // Configure connection factory for Oracle Database
        poolDataSource.setConnectionFactoryClassName("oracle.jdbc.pool.OracleDataSource");
        poolDataSource.setURL(dbUrl);
        poolDataSource.setUser(dbUsername);
        poolDataSource.setPassword(dbPassword);

        // Configure Pool Settings (Enterprise Production Tuning)
        poolDataSource.setInitialPoolSize(5);
        poolDataSource.setMinPoolSize(5);
        poolDataSource.setMaxPoolSize(20);
        
        // Timeout configurations
        poolDataSource.setConnectionWaitTimeout(10); // Seconds to wait for a connection
        poolDataSource.setInactiveConnectionTimeout(60); // Seconds before reclaiming inactive connection
        poolDataSource.setTimeoutCheckInterval(30); // Frequency to check for timeouts
        
        // Statement caching (performance improvement for re-used queries)
        poolDataSource.setMaxStatements(10);

        // Connection validation to ensure checked-out connections are alive
        poolDataSource.setValidateConnectionOnBorrow(true);
        poolDataSource.setSQLForValidateConnection("SELECT 1 FROM DUAL");

        System.out.println("Oracle UCP DataSource configured successfully. Min Pool Size: " 
                + poolDataSource.getMinPoolSize() + ", Max Pool Size: " + poolDataSource.getMaxPoolSize());
        
        return poolDataSource;
    }
}
