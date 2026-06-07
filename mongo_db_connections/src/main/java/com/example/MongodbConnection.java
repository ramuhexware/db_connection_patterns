package com.example;

import java.util.List;

import org.bson.Document;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Updates;

public class MongodbConnection {
    public static void main(String[] args) {
        // 1. Connection String (includes credentials from the Docker setup)
        String connectionString = "mongodb://admin:password@localhost:27017";

        // 2. Create the MongoClient (Using try-with-resources to ensure it closes)
        try (MongoClient mongoClient = MongoClients.create(connectionString)) {
            
            // 3. Connect to a Database (will be created if it doesn't exist)
            MongoDatabase database = mongoClient.getDatabase("company_db");

            // 4. Get a Collection
            MongoCollection<Document> collection = database.getCollection("employees");

            System.out.println("Connected successfully to MongoDB!");

            // --- CRUD OPERATIONS ---

            // A. CREATE: Insert a Document
            Document newEmployee = new Document("name", "Alice")
                    .append("role", "Developer")
                    .append("age", 28)
                    .append("skills", List.of("Java", "MongoDB", "Docker"));
            
            collection.insertOne(newEmployee);
            System.out.println("Inserted employee: " + newEmployee.toJson());

            // B. READ: Find a Document
            Document foundEmployee = collection.find(Filters.eq("name", "Alice")).first();
            if (foundEmployee != null) {
                System.out.println("Found Alice: " + foundEmployee.getString("role"));
            }

            // C. UPDATE: Change Alice's role
            collection.updateOne(
                    Filters.eq("name", "Alice"), 
                    Updates.set("role", "Senior Developer")
            );
            System.out.println("Updated Alice's role.");

            // D. DELETE: Remove Alice
            // collection.deleteOne(Filters.eq("name", "Alice"));
            // System.out.println("Deleted Alice.");

            // E. LIST ALL: Iterate through collection
            System.out.println("Current Employees:");
            for (Document doc : collection.find()) {
                System.out.println("- " + doc.toJson());
            }

           
            // 2. Access database and collection
            
            // --- OPTION A: Read ALL documents ---
            System.out.println("Reading all documents:");
            collection.find().forEach(doc -> System.out.println(doc.toJson()));

            // --- OPTION B: Read with a FILTER (e.g., age > 25) ---
            System.out.println("\nReading users older than 25:");
            collection.find(Filters.gt("age", 25))
                      .forEach(doc -> System.out.println(doc.toJson()));

            // --- OPTION C: Read specific FIELDS (Projections) ---
            // This only returns the 'name' field and excludes the '_id' field
            System.out.println("\nReading only names:");
            collection.find()
                      .projection(Projections.fields(Projections.include("name"), Projections.excludeId()))
                      .forEach(doc -> System.out.println(doc.toJson()));

            // --- OPTION D: Get the FIRST matching document ---
            Document firstUser = collection.find(Filters.eq("name", "John")).first();
            if (firstUser != null) {
                System.out.println("\nFound John: " + firstUser.getString("email"));
            }
        

        } catch (Exception e) {
            System.err.println("An error occurred: " + e.getMessage());
        }
    }
}