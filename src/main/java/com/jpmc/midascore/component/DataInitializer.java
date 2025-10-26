package com.jpmc.midascore.component;

import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;

    public DataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Create and save users with IDs 1-10 to match your test data
        for (long i = 1; i <= 10; i++) {
            UserRecord user = new UserRecord("User" + i, 1000.0f);
            userRepository.save(user);
            System.out.println("Created user: " + user.getId() + " - " + user.getName());
        }

        // REMOVE THIS - UserPopulator will create waldorf
        // UserRecord waldorf = new UserRecord("waldorf", 1000.0f);
        // userRepository.save(waldorf);
        // System.out.println("Created user: " + waldorf.getId() + " - " + waldorf.getName());

        System.out.println("Database initialized with users 1-10");
    }
}