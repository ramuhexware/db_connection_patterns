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

            // CREATE: Save a new user
           // User newUser = new User("John Doe");
          // session.persist(newUser);

            // READ: Get all users
            List<User> users = session.createQuery("from User", User.class).list();
            for (User u : users) {
                System.out.println("Retrieved User: " + u.getName() + " with ID: " + u.getId());
            }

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