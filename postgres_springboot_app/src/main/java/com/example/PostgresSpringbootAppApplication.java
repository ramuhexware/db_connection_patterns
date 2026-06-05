package com.example;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class PostgresSpringbootAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(PostgresSpringbootAppApplication.class, args);
	}
	
	@Bean
    CommandLineRunner run(UserService userService) {
        return args -> {
            // Saving only the name
            userService.createUser("Amol");
            
            System.out.println("Printing all users from DB:");
            userService.getAllUsers().forEach(user -> 
                System.out.println("ID: " + user.getId() + ", Name: " + user.getName()));
        };
    }
}
