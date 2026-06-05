package com.example;


import io.r2dbc.spi.Connection;
import io.r2dbc.spi.ConnectionFactories;
import io.r2dbc.spi.ConnectionFactory;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class ReactiveExample {
    public static void main(String[] args) {
        ConnectionFactory connectionFactory = ConnectionFactories.get("r2dbc:postgresql://postgres:postgres@localhost:5432/testdb");

        // 1. Start with Mono (since we are creating ONE connection)
        Mono.from(connectionFactory.create())
            .flatMapMany((Connection conn) -> 
                // 2. Explicitly wrap execute() in Flux.from() to satisfy flatMapMany
                Flux.from(conn.createStatement("SELECT name FROM users").execute())
                    .flatMap(result -> 
                        // 3. result.map returns a Publisher, so we flatMap it
                        result.map((row, meta) -> row.get("name", String.class))
                    )
                    // 4. Crucial: Close the connection after the stream finishes
                    .concatWith(Flux.from(conn.close()).then(Mono.empty()))
                    .onErrorResume(e -> Flux.from(conn.close()).then(Mono.error(e)))
            )
            .doOnNext(System.out::println)
            .blockLast(); 
    }
}