package com.example;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface ReactiveDocumentUserRepository extends ReactiveMongoRepository<DocumentUser, String> {
    Mono<DocumentUser> findByName(String name);
}
