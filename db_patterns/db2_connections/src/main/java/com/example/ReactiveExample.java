package com.example;

import com.ibm.db2.r2dbc.DB2ConnectionConfiguration;
import com.ibm.db2.r2dbc.DB2ConnectionFactory;
import io.r2dbc.spi.Connection;
import reactor.core.publisher.Mono;
import java.time.Duration;
 
public class ReactiveExample {
    public static void main(String[] args) {
        // 1. Configure the connection using official stable reactive configuration
        DB2ConnectionConfiguration config = DB2ConnectionConfiguration.builder()
                .database("MYDB")
                .host("localhost")
                .port(50000)
                .username("db2user")
                .password("password123")
                .build();
 
        DB2ConnectionFactory factory = new DB2ConnectionFactory(config);
        System.out.println("Reactive Connection Factory initialized. Starting CRUD pipeline...");
 
        // 2. Establish connection and execute sequence of non-blocking operations
        Mono.from(factory.create())
                .flatMap(conn -> {
                    System.out.println("Successfully connected using Reactive Driver!");
                    return dropTableIfExists(conn)
                            .then(createTable(conn))
                            .then(insertUser(conn))
                            .then(readUser(conn))
                            .then(updateUser(conn))
                            .then(readUser(conn)) // verify update
                            .then(deleteUser(conn))
                            .then(dropTable(conn))
                            .doOnError(err -> System.err.println("Pipeline error: " + err.getMessage()))
                            .doFinally(signalType -> {
                                System.out.println("Pipeline finished. Closing reactive connection.");
                                Mono.from(conn.close()).subscribe();
                            });
                })
                // Block the main thread to allow the async operations to run and print output
                .block(Duration.ofSeconds(15));
    }

    private static Mono<Void> dropTableIfExists(Connection conn) {
        return Mono.from(conn.createStatement("DROP TABLE USERS").execute())
                .onErrorResume(e -> Mono.empty()) // Ignore table not found errors
                .then();
    }

    private static Mono<Void> createTable(Connection conn) {
        return Mono.from(conn.createStatement("CREATE TABLE USERS (ID INT PRIMARY KEY, NAME VARCHAR(50), EMAIL VARCHAR(50))").execute())
                .doOnSuccess(res -> System.out.println("USERS table created successfully."))
                .then();
    }

    private static Mono<Void> insertUser(Connection conn) {
        return Mono.from(conn.createStatement("INSERT INTO USERS (ID, NAME, EMAIL) VALUES ($1, $2, $3)")
                .bind("$1", 3)
                .bind("$2", "Charlie")
                .bind("$3", "charlie@example.com")
                .execute())
                .flatMap(result -> Mono.from(result.getRowsUpdated()))
                .doOnNext(rows -> System.out.println("[CREATE] Inserted user Charlie. Rows updated: " + rows))
                .then();
    }

    private static Mono<Void> readUser(Connection conn) {
        return Mono.from(conn.createStatement("SELECT ID, NAME, EMAIL FROM USERS WHERE ID = $1")
                .bind("$1", 3)
                .execute())
                .flatMapMany(result -> result.map((row, metadata) -> 
                    "ID: " + row.get("ID", Integer.class) + 
                    ", Name: " + row.get("NAME", String.class) + 
                    ", Email: " + row.get("EMAIL", String.class)
                ))
                .doOnNext(userInfo -> System.out.println("[READ] Retrieved User details: " + userInfo))
                .then();
    }

    private static Mono<Void> updateUser(Connection conn) {
        return Mono.from(conn.createStatement("UPDATE USERS SET EMAIL = $1 WHERE ID = $2")
                .bind("$1", "charlie.new@example.com")
                .bind("$2", 3)
                .execute())
                .flatMap(result -> Mono.from(result.getRowsUpdated()))
                .doOnNext(rows -> System.out.println("[UPDATE] Charlie's email updated. Rows updated: " + rows))
                .then();
    }

    private static Mono<Void> deleteUser(Connection conn) {
        return Mono.from(conn.createStatement("DELETE FROM USERS WHERE ID = $1")
                .bind("$1", 3)
                .execute())
                .flatMap(result -> Mono.from(result.getRowsUpdated()))
                .doOnNext(rows -> System.out.println("[DELETE] User Charlie deleted. Rows updated: " + rows))
                .then();
    }

    private static Mono<Void> dropTable(Connection conn) {
        return Mono.from(conn.createStatement("DROP TABLE USERS").execute())
                .doOnSuccess(res -> System.out.println("Cleaned up: USERS table dropped."))
                .then();
    }
}
