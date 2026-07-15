package com.example;

import dev.morphia.Datastore;
import dev.morphia.Morphia;
import dev.morphia.UpdateOptions;
import com.mongodb.client.MongoClients;
import static dev.morphia.query.filters.Filters.eq;
import dev.morphia.query.updates.UpdateOperators;

public class MorphiaExample {
    public static void main(String[] args) {
        // 1. Setup Morphia Datastore
        Datastore datastore = Morphia.createDatastore(
            MongoClients.create("mongodb://admin:password@localhost:27017"), 
            "company_db"
        );
        
        // 2. Map the entity class
        datastore.getMapper().map(User.class);
        System.out.println("Morphia initialized and User entity mapped successfully.");

        // --- CRUD OPERATIONS ---

        // A. CREATE: Save a new User
        User user = new User("Alice", "alice@example.com", 25);
        datastore.save(user);
        System.out.println("Saved new User: " + user);

        // B. READ: Query the User by name
        User foundUser = datastore.find(User.class)
                                  .filter(eq("name", "Alice"))
                                  .iterator()
                                  .tryNext(); // Retrieve the first matching document
        
        if (foundUser != null) {
            System.out.println("Query Result - Found Alice: " + foundUser);
        } else {
            System.out.println("Query Result - Alice not found.");
        }

        // C. UPDATE: Modify the user's age to 26 and add/update email
        datastore.find(User.class)
                 .filter(eq("name", "Alice"))
                 .update(new UpdateOptions(), UpdateOperators.set("age", 26));
        System.out.println("Updated Alice's age to 26.");

        // Read again to verify the update
        User updatedUser = datastore.find(User.class)
                                    .filter(eq("name", "Alice"))
                                    .iterator()
                                    .tryNext();
        System.out.println("Verification - Retrieved after update: " + updatedUser);

        // D. DELETE: Remove the user from the database
        datastore.find(User.class)
                 .filter(eq("name", "Alice"))
                 .delete();
        System.out.println("Deleted Alice from collection.");

        // Final verification
        User deletedUser = datastore.find(User.class)
                                    .filter(eq("name", "Alice"))
                                    .iterator()
                                    .tryNext();
        System.out.println("Final check - Is Alice still in DB? " + (deletedUser != null ? "Yes" : "No"));
    }
}
