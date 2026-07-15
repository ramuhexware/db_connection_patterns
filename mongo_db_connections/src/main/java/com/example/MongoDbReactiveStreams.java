package com.example;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.reactivestreams.client.MongoClient;
import com.mongodb.reactivestreams.client.MongoClients;
import com.mongodb.reactivestreams.client.MongoCollection;
import com.mongodb.reactivestreams.client.MongoDatabase;
import org.bson.Document;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;
import com.mongodb.client.result.DeleteResult;
import reactor.core.publisher.Mono;
import java.time.Duration;

public class MongoDbReactiveStreams {
    public static void main(String[] args) {
        ConnectionString connectionString = new ConnectionString("mongodb://localhost:27017");
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(connectionString)
                .build();
 
        // Create MongoClient using the reactive streams driver
        MongoClient mongoClient = MongoClients.create(settings);
        MongoDatabase database = mongoClient.getDatabase("myDatabase");
        MongoCollection<Document> collection = database.getCollection("items");
        
        System.out.println("Created MongoDB Reactive Streams MongoClient!");

        // A. CREATE: Insert a document
        Document item = new Document("name", "Laptop")
                .append("category", "Electronics")
                .append("price", 999.99);
        Mono<InsertOneResult> insertOp = Mono.from(collection.insertOne(item));

        // B. READ: Find the inserted document
        Mono<Document> readOp = Mono.from(collection.find(Filters.eq("name", "Laptop")).first());

        // C. UPDATE: Update the price of the item
        Mono<UpdateResult> updateOp = Mono.from(
                collection.updateOne(Filters.eq("name", "Laptop"), Updates.set("price", 899.99))
        );

        // D. DELETE: Remove the item
        Mono<DeleteResult> deleteOp = Mono.from(collection.deleteOne(Filters.eq("name", "Laptop")));

        // Execute the Reactive Pipeline sequentially
        System.out.println("Starting sequential Reactive Streams CRUD execution...");
        
        insertOp
                .doOnNext(res -> System.out.println("[CREATE] Inserted document. ID: " + res.getInsertedId()))
                .then(readOp)
                .doOnNext(doc -> System.out.println("[READ] Retrieved: " + doc.toJson()))
                .then(updateOp)
                .doOnNext(res -> System.out.println("[UPDATE] Modified count: " + res.getModifiedCount()))
                .then(readOp) // verify update
                .doOnNext(doc -> System.out.println("[READ-VERIFY] Updated document: " + doc.toJson()))
                .then(deleteOp)
                .doOnNext(res -> System.out.println("[DELETE] Deleted count: " + res.getDeletedCount()))
                .doOnError(err -> System.err.println("Pipeline error: " + err.getMessage()))
                .doFinally(signalType -> {
                    System.out.println("Closing Reactive Streams MongoClient.");
                    mongoClient.close();
                })
                .block(Duration.ofSeconds(10));
    }
}