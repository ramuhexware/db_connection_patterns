package com.example;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

// Exclude DataSourceAutoConfiguration so that our custom configurations in PrimaryDbConfig and SecondaryDbConfig take full effect
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class PostgresSpringbootAppApplication {

    static {
        // Pre-initialize databases if they don't exist
        try (Connection conn = DriverManager.getConnection("jdbc:postgresql://localhost:5432/postgres", "postgres", "postgres");
             Statement stmt = conn.createStatement()) {
            
            ResultSet rs = conn.getMetaData().getCatalogs();
            boolean testdbExists = false;
            boolean secondaryExists = false;
            while (rs.next()) {
                String dbName = rs.getString(1);
                if ("testdb".equals(dbName)) {
                    testdbExists = true;
                } else if ("testdb_secondary".equals(dbName)) {
                    secondaryExists = true;
                }
            }
            if (!testdbExists) {
                stmt.executeUpdate("CREATE DATABASE testdb");
                System.out.println("Pre-init: Created primary database 'testdb'.");
            } else {
                System.out.println("Pre-init: Primary database 'testdb' already exists.");
            }
            if (!secondaryExists) {
                stmt.executeUpdate("CREATE DATABASE testdb_secondary");
                System.out.println("Pre-init: Created secondary database 'testdb_secondary'.");
            } else {
                System.out.println("Pre-init: Secondary database 'testdb_secondary' already exists.");
            }
        } catch (Exception e) {
            System.err.println("Pre-init warning: Could not verify/create databases: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SpringApplication.run(PostgresSpringbootAppApplication.class, args);
    }
    
    @Bean
    @Profile("!test")
    CommandLineRunner run(UserService userService, DocumentUserService documentUserService) {
        return args -> {
            // --- JPA/PostgreSQL Dual DB Demo ---
            System.out.println("\n=== PostgreSQL Dual Database JPA Demo ===");
            try {
                // 1. Create a user in Primary DB
                User primaryUser = userService.createUserInPrimary("Alice Primary");
                System.out.println("Saved User to PRIMARY database: " + primaryUser.getName());

                // 2. Create a user in Secondary DB
                User secondaryUser = userService.createUserInSecondary("Bob Secondary");
                System.out.println("Saved User to SECONDARY database: " + secondaryUser.getName());

                // 3. List all users from Primary DB
                System.out.println("\n--- Listing Users in PRIMARY Database ---");
                userService.getAllPrimaryUsers().forEach(user -> 
                    System.out.println("PRIMARY DB -> ID: " + user.getId() + ", Name: " + user.getName())
                );

                // 4. List all users from Secondary DB
                System.out.println("\n--- Listing Users in SECONDARY Database ---");
                userService.getAllSecondaryUsers().forEach(user -> 
                    System.out.println("SECONDARY DB -> ID: " + user.getId() + ", Name: " + user.getName())
                );

            } catch (Exception e) {
                System.err.println("PostgreSQL Dual DB operation failed: " + e.getMessage());
                e.printStackTrace();
            }

            // --- Spring Data MongoDB Demo ---
            System.out.println("\n=== Spring Data MongoDB Demo ===");
            try {
                // 1. Save using Repository
                DocumentUser savedRepoUser = documentUserService.saveUserWithRepository("Charlie", 28);
                System.out.println("[REPOS] Saved user via MongoRepository: " + savedRepoUser);

                // 2. Save using Template
                documentUserService.saveUserWithTemplate("Dave", 32);
                System.out.println("[TEMPLATE] Saved user via MongoTemplate: Dave (32)");

                // 3. Find via Repository
                DocumentUser foundUser = documentUserService.findByNameWithRepository("Charlie");
                System.out.println("[REPOS] Found Charlie via Repository: " + foundUser);

                // 4. Update via Template
                documentUserService.updateUserAgeWithTemplate("Charlie", 29);
                System.out.println("[TEMPLATE] Updated Charlie's age to 29 via MongoTemplate");

                // 5. Read all with Repository
                System.out.println("[REPOS] All MongoDB Users in Collection:");
                documentUserService.getAllUsersWithRepository().forEach(System.out::println);

                // 6. Custom query via Template
                System.out.println("[TEMPLATE] Users older than 30:");
                documentUserService.findUsersOlderThanWithTemplate(30).forEach(System.out::println);

                // Cleanup Demo Data
                documentUserService.deleteUserWithRepository(savedRepoUser);
                DocumentUser dave = documentUserService.findByNameWithRepository("Dave");
                if (dave != null) {
                    documentUserService.deleteUserWithRepository(dave);
                }
                System.out.println("Cleaned up MongoDB demo users.");

            } catch (Exception e) {
                System.out.println("MongoDB operation failed (is MongoDB running?): " + e.getMessage());
            }
        };
    }
}
