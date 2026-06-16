package com.networkbanking.auth.config;

import com.networkbanking.auth.entity.User;
import com.networkbanking.auth.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDemoUser(UserRepository userRepository) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }

            User demo = new User();
            demo.setFullName("Demo User");
            demo.setEmail("demo@networkbank.com");
            demo.setMobile("9876543210");
            demo.setPasswordHash(Integer.toHexString("password123".hashCode()));
            userRepository.save(demo);
        };
    }
}
