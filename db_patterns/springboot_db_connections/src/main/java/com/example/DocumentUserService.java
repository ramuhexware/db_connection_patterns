package com.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 3. Spring Data MongoDB Integration Service
 * ------------------------------------------
 * Demonstrates how to perform MongoDB CRUD operations using:
 *  - MongoRepository: Custom interface extending MongoRepository for boilerplate-free CRUD.
 *  - MongoTemplate: Fluent, programmatic API for more complex, dynamic queries.
 */
@Service
public class DocumentUserService {

    private final DocumentUserRepository userRepository;
    private final MongoTemplate mongoTemplate;

    @Autowired
    public DocumentUserService(DocumentUserRepository userRepository, MongoTemplate mongoTemplate) {
        this.userRepository = userRepository;
        this.mongoTemplate = mongoTemplate;
    }

    // ==========================================
    // A. Using MongoRepository Pattern
    // ==========================================

    public DocumentUser saveUserWithRepository(String name, int age) {
        DocumentUser user = new DocumentUser(name, age);
        return userRepository.save(user);
    }

    public List<DocumentUser> getAllUsersWithRepository() {
        return userRepository.findAll();
    }

    public DocumentUser findByNameWithRepository(String name) {
        return userRepository.findByName(name);
    }

    public void deleteUserWithRepository(DocumentUser user) {
        userRepository.delete(user);
    }

    // ==========================================
    // B. Using MongoTemplate Pattern
    // ==========================================

    public void saveUserWithTemplate(String name, int age) {
        DocumentUser user = new DocumentUser(name, age);
        mongoTemplate.save(user);
    }

    public List<DocumentUser> findUsersOlderThanWithTemplate(int age) {
        Query query = new Query();
        query.addCriteria(Criteria.where("age").gt(age));
        return mongoTemplate.find(query, DocumentUser.class);
    }

    public void updateUserAgeWithTemplate(String name, int newAge) {
        Query query = new Query();
        query.addCriteria(Criteria.where("name").is(name));
        
        Update update = new Update();
        update.set("age", newAge);
        
        mongoTemplate.updateFirst(query, update, DocumentUser.class);
    }
}
