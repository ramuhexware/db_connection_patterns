package com.example;

import com.example.repository.primary.PrimaryUserRepository;
import com.example.repository.secondary.SecondaryUserRepository;
import com.example.repository.db2.Db2UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {

    private final PrimaryUserRepository primaryUserRepository;
    private final SecondaryUserRepository secondaryUserRepository;
    private final Db2UserRepository db2UserRepository;

    public UserService(PrimaryUserRepository primaryUserRepository, 
                       SecondaryUserRepository secondaryUserRepository,
                       java.util.Optional<Db2UserRepository> db2UserRepositoryOpt) {
        this.primaryUserRepository = primaryUserRepository;
        this.secondaryUserRepository = secondaryUserRepository;
        this.db2UserRepository = db2UserRepositoryOpt.orElse(null);
    }

    public User createUserInPrimary(String name) {
        System.out.println("Saving User '" + name + "' to the Primary Database...");
        return primaryUserRepository.save(new User(name));
    }

    public User createUserInSecondary(String name) {
        System.out.println("Saving User '" + name + "' to the Secondary Database...");
        return secondaryUserRepository.save(new User(name));
    }

    public User createUserInDb2(String name) {
        System.out.println("Saving User '" + name + "' to the DB2 Database...");
        return db2UserRepository.save(new User(name));
    }

    public List<User> getAllPrimaryUsers() {
        return primaryUserRepository.findAll();
    }

    public List<User> getAllSecondaryUsers() {
        return secondaryUserRepository.findAll();
    }

    public List<User> getAllDb2Users() {
        return db2UserRepository.findAll();
    }
}