package com.example;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface DocumentUserRepository extends MongoRepository<DocumentUser, String> {
    DocumentUser findByName(String name);
}
