package com.example;

import com.example.repository.primary.PrimaryUserRepository;
import com.example.repository.secondary.SecondaryUserRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {

    private final PrimaryUserRepository primaryUserRepository;
    private final SecondaryUserRepository secondaryUserRepository;

    public UserService(PrimaryUserRepository primaryUserRepository, 
                       SecondaryUserRepository secondaryUserRepository) {
        this.primaryUserRepository = primaryUserRepository;
        this.secondaryUserRepository = secondaryUserRepository;
    }

    public User createUserInPrimary(String name) {
        System.out.println("Saving User '" + name + "' to the Primary Database...");
        return primaryUserRepository.save(new User(name));
    }

    public User createUserInSecondary(String name) {
        System.out.println("Saving User '" + name + "' to the Secondary Database...");
        return secondaryUserRepository.save(new User(name));
    }

    public List<User> getAllPrimaryUsers() {
        return primaryUserRepository.findAll();
    }

    public List<User> getAllSecondaryUsers() {
        return secondaryUserRepository.findAll();
    }
}