package com.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ReactiveDocumentUserService {

    private final ReactiveDocumentUserRepository userRepository;
    private final ReactiveMongoTemplate reactiveMongoTemplate;

    @Autowired
    public ReactiveDocumentUserService(ReactiveDocumentUserRepository userRepository, 
                                       ReactiveMongoTemplate reactiveMongoTemplate) {
        this.userRepository = userRepository;
        this.reactiveMongoTemplate = reactiveMongoTemplate;
    }

    // ==========================================
    // A. Using ReactiveMongoRepository Pattern
    // ==========================================

    public Mono<DocumentUser> saveUserWithRepository(String name, int age) {
        DocumentUser user = new DocumentUser(name, age);
        return userRepository.save(user);
    }

    public Flux<DocumentUser> getAllUsersWithRepository() {
        return userRepository.findAll();
    }

    public Mono<DocumentUser> findByNameWithRepository(String name) {
        return userRepository.findByName(name);
    }

    public Mono<Void> deleteUserWithRepository(DocumentUser user) {
        return userRepository.delete(user);
    }

    // ==========================================
    // B. Using ReactiveMongoTemplate Pattern
    // ==========================================

    public Mono<DocumentUser> saveUserWithTemplate(String name, int age) {
        DocumentUser user = new DocumentUser(name, age);
        return reactiveMongoTemplate.save(user);
    }

    public Flux<DocumentUser> findUsersOlderThanWithTemplate(int age) {
        Query query = new Query();
        query.addCriteria(Criteria.where("age").gt(age));
        return reactiveMongoTemplate.find(query, DocumentUser.class);
    }

    public Mono<Void> updateUserAgeWithTemplate(String name, int newAge) {
        Query query = new Query();
        query.addCriteria(Criteria.where("name").is(name));
        
        Update update = new Update();
        update.set("age", newAge);
        
        return reactiveMongoTemplate.updateFirst(query, update, DocumentUser.class).then();
    }
}
