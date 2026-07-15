package com.example;
 
import java.util.List;
 
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
 
public class HibernateApp {
    public static void main(String[] args) {
        
        // 1. Create SessionFactory from hibernate.cfg.xml
        SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(User.class)
                .buildSessionFactory();
 
        // 2. Open a Session
        Session session = factory.openSession();
        Transaction transaction = null;
 
        try {
            transaction = session.beginTransaction();
 
            // A. CREATE: Save a new user
            User newUser = new User("Dave");
            session.persist(newUser);
            System.out.println("[CREATE] Saved user: " + newUser.getName() + " with ID: " + newUser.getId());
 
            // B. READ: Retrieve the user by ID
            User retrievedUser = session.get(User.class, newUser.getId());
            System.out.println("[READ] Retrieved User: ID=" + retrievedUser.getId() + ", Name=" + retrievedUser.getName());
 
            // C. UPDATE: Modify user's name
            retrievedUser.setName("Dave Grohl");
            session.merge(retrievedUser);
            System.out.println("[UPDATE] Updated name to: " + retrievedUser.getName());

            // Query database list to verify update
            List<User> users = session.createQuery("from User", User.class).list();
            for (User u : users) {
                System.out.println("[READ-LIST] User in Database: ID=" + u.getId() + ", Name=" + u.getName());
            }
 
            // D. DELETE: Remove the user
            session.remove(retrievedUser);
            System.out.println("[DELETE] Removed user Dave Grohl from database.");

            // Verify deletion
            User afterDelete = session.get(User.class, newUser.getId());
            System.out.println("[READ-VERIFY] Is user still in DB? " + (afterDelete != null ? "Yes" : "No"));

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        } finally {
            session.close();
            factory.close();
        }
    }
}