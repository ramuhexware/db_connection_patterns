package com.example;
 
import io.r2dbc.spi.Connection;
import io.r2dbc.spi.ConnectionFactories;
import io.r2dbc.spi.ConnectionFactory;
import reactor.core.publisher.Mono;
import java.time.Duration;
 
public class ReactiveExample {
    public static void main(String[] args) {
        ConnectionFactory connectionFactory = ConnectionFactories.get("r2dbc:postgresql://postgres:postgres@localhost:5432/testdb");
        System.out.println("Reactive Connection Factory initialized. Starting CRUD pipeline...");
 
        Mono.from(connectionFactory.create())
                .flatMap(conn -> {
                    System.out.println("Reactive connection established!");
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
                .block(Duration.ofSeconds(15));
    }

    private static Mono<Void> dropTableIfExists(Connection conn) {
        return Mono.from(conn.createStatement("DROP TABLE IF EXISTS users").execute())
                .then();
    }

    private static Mono<Void> createTable(Connection conn) {
        return Mono.from(conn.createStatement("CREATE TABLE users (id SERIAL PRIMARY KEY, name VARCHAR(50))").execute())
                .doOnSuccess(res -> System.out.println("users table created successfully."))
                .then();
    }

    private static Mono<Void> insertUser(Connection conn) {
        return Mono.from(conn.createStatement("INSERT INTO users (name) VALUES ($1)")
                .bind("$1", "Charlie")
                .execute())
                .flatMap(result -> Mono.from(result.getRowsUpdated()))
                .doOnNext(rows -> System.out.println("[CREATE] Inserted user Charlie. Rows updated: " + rows))
                .then();
    }

    private static Mono<Void> readUser(Connection conn) {
        return Mono.from(conn.createStatement("SELECT name FROM users")
                .execute())
                .flatMapMany(result -> result.map((row, metadata) -> row.get("name", String.class)))
                .doOnNext(name -> System.out.println("[READ] Retrieved user name: " + name))
                .then();
    }

    private static Mono<Void> updateUser(Connection conn) {
        return Mono.from(conn.createStatement("UPDATE users SET name = $1 WHERE name = $2")
                .bind("$1", "Charlie Bucket")
                .bind("$2", "Charlie")
                .execute())
                .flatMap(result -> Mono.from(result.getRowsUpdated()))
                .doOnNext(rows -> System.out.println("[UPDATE] Charlie's name updated to Charlie Bucket. Rows updated: " + rows))
                .then();
    }

    private static Mono<Void> deleteUser(Connection conn) {
        return Mono.from(conn.createStatement("DELETE FROM users WHERE name = $1")
                .bind("$1", "Charlie Bucket")
                .execute())
                .flatMap(result -> Mono.from(result.getRowsUpdated()))
                .doOnNext(rows -> System.out.println("[DELETE] User Charlie Bucket deleted. Rows updated: " + rows))
                .then();
    }

    private static Mono<Void> dropTable(Connection conn) {
        return Mono.from(conn.createStatement("DROP TABLE IF EXISTS users").execute())
                .doOnSuccess(res -> System.out.println("Cleaned up: users table dropped."))
                .then();
    }
}