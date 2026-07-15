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
import reactor.core.publisher.Mono;

// Exclude DataSourceAutoConfiguration so that our custom configurations in PrimaryDbConfig, SecondaryDbConfig and Db2DbConfig take full effect
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class SpringbootDbConnectionsApplication {

    static {
        // Pre-initialize PostgreSQL databases if they don't exist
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
            System.err.println("Pre-init warning: Could not verify/create PostgreSQL databases: " + e.getMessage());
        }

        // Check if DB2 database is available
        try {
            Class.forName("com.ibm.db2.jcc.DB2Driver");
            try (Connection conn = DriverManager.getConnection("jdbc:db2://localhost:50000/MYDB", "db2user", "password123")) {
                System.out.println("Pre-init: DB2 database 'MYDB' is accessible.");
            }
        } catch (Exception e) {
            System.err.println("Pre-init warning: Could not connect to DB2 database: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SpringApplication.run(SpringbootDbConnectionsApplication.class, args);
    }
    
    @Bean
    @Profile("!test")
    CommandLineRunner run(UserService userService, DocumentUserService documentUserService, ReactiveDocumentUserService reactiveDocumentUserService) {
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
            }

            // --- JPA/DB2 DB Demo ---
            System.out.println("\n=== DB2 Database JPA Demo ===");
            try {
                // 1. Create a user in DB2 DB
                User db2User = userService.createUserInDb2("Charlie DB2");
                System.out.println("Saved User to DB2 database: " + db2User.getName());

                // 2. List all users from DB2 DB
                System.out.println("\n--- Listing Users in DB2 Database ---");
                userService.getAllDb2Users().forEach(user -> 
                    System.out.println("DB2 DB -> ID: " + user.getId() + ", Name: " + user.getName())
                );

            } catch (Exception e) {
                System.err.println("DB2 DB operation failed (is DB2 running?): " + e.getMessage());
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

            // --- Spring Data Reactive MongoDB Demo ---
            System.out.println("\n=== Spring Data Reactive MongoDB Demo ===");
            try {
                // 1. Save using Reactive Repository
                reactiveDocumentUserService.saveUserWithRepository("Eve Reactive", 25)
                    .flatMap(savedUser -> {
                        System.out.println("[REACTIVE REPOS] Saved user: " + savedUser);
                        // 2. Find using Reactive Repository
                        return reactiveDocumentUserService.findByNameWithRepository("Eve Reactive");
                    })
                    .flatMap(foundUser -> {
                        System.out.println("[REACTIVE REPOS] Found user: " + foundUser);
                        // 3. Update using Reactive Template
                        return reactiveDocumentUserService.updateUserAgeWithTemplate("Eve Reactive", 26)
                            .then(Mono.just(foundUser));
                    })
                    .flatMap(user -> {
                        // 4. Retrieve all users reactively
                        System.out.println("[REACTIVE REPOS] Listing all users:");
                        return reactiveDocumentUserService.getAllUsersWithRepository()
                            .doOnNext(u -> System.out.println("  -> " + u))
                            .then(Mono.just(user));
                    })
                    .flatMap(user -> {
                        // Cleanup
                        return reactiveDocumentUserService.deleteUserWithRepository(user);
                    })
                    .doOnSuccess(v -> System.out.println("Reactive MongoDB Demo Completed successfully."))
                    .block(); // Block here only for demo synchronization in main thread execution
            } catch (Exception e) {
                System.out.println("Reactive MongoDB operation failed (is MongoDB running?): " + e.getMessage());
            }
        };
    }
}
