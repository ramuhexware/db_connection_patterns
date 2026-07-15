package com.example;

import org.bson.Document;
import com.mongodb.reactivestreams.client.MongoClient;
import com.mongodb.reactivestreams.client.MongoClients;
import com.mongodb.reactivestreams.client.MongoCollection;
import com.mongodb.reactivestreams.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;
import com.mongodb.client.result.DeleteResult;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * 2. Java Reactive Streams Driver (mongodb-driver-reactivestreams)
 * ---------------------------------------------------------------
 * This sample code demonstrates an asynchronous, non-blocking connection to MongoDB.
 * It uses the MongoDB Reactive Streams Driver and wraps its standard Publishers into
 * Project Reactor's Mono and Flux for a clean, modern, and expressive reactive pipeline.
 */
public class ReactiveMongodbConnection {
    public static void main(String[] args) {
        // 1. Connection URI matching docker-compose credentials
        String connectionString = "mongodb://admin:password@localhost:27017";

        // 2. Create the non-blocking MongoClient
        MongoClient mongoClient = MongoClients.create(connectionString);
        MongoDatabase database = mongoClient.getDatabase("company_db");
        MongoCollection<Document> collection = database.getCollection("employees");

        System.out.println("Reactive MongoClient successfully initialized!");

        // --- ASYNC PIPELINE DEFINITIONS ---

        // A. CREATE: Define document insertion wrapped in a Mono
        Document newEmployee = new Document("name", "Bob")
                .append("role", "Developer")
                .append("age", 30)
                .append("email", "bob@example.com");
        
        Mono<InsertOneResult> insertOperation = Mono.from(collection.insertOne(newEmployee));

        // B. READ: Define finding the inserted document wrapped in a Mono
        Mono<Document> readOperation = Mono.from(collection.find(Filters.eq("name", "Bob")).first());

        // C. UPDATE: Define changing Bob's role wrapped in a Mono
        Mono<UpdateResult> updateOperation = Mono.from(
                collection.updateOne(Filters.eq("name", "Bob"), Updates.set("role", "Lead Developer"))
        );

        // D. LIST ALL: Define listing all documents wrapped in a Flux
        Flux<Document> listOperation = Flux.from(collection.find());

        // E. DELETE: Define cleaning up Bob's record wrapped in a Mono
        Mono<DeleteResult> deleteOperation = Mono.from(collection.deleteOne(Filters.eq("name", "Bob")));

        // --- CHUNKING AND EXECUTING THE PIPELINE ---
        System.out.println("Starting sequential reactive execution...");

        insertOperation
                .doOnNext(res -> System.out.println("[CREATE] Inserted employee ID: " + res.getInsertedId()))
                .then(readOperation)
                .doOnNext(doc -> System.out.println("[READ] Retrieved from DB: " + doc.toJson()))
                .then(updateOperation)
                .doOnNext(res -> System.out.println("[UPDATE] Bob's role updated. Modified count: " + res.getModifiedCount()))
                .thenMany(listOperation)
                .doOnNext(doc -> System.out.println("[LIST] Employee in collection: " + doc.toJson()))
                .then(deleteOperation)
                .doOnNext(res -> System.out.println("[DELETE] Removed Bob. Deleted count: " + res.getDeletedCount()))
                .doOnError(err -> System.err.println("Error encountered in pipeline: " + err.getMessage()))
                .doFinally(signalType -> {
                    System.out.println("Pipeline completed. Closing Reactive MongoClient.");
                    mongoClient.close();
                })
                // For a command-line demo, block the main thread to allow the async operations to run and log
                .block(Duration.ofSeconds(10));
    }
}
