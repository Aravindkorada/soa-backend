package com.apothecary.user.config;

import com.apothecary.user.entity.Role;
import com.apothecary.user.entity.User;
import com.apothecary.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Seed Admin user
        if (!userRepository.existsByEmail("admin@apothecary.com")) {
            User admin = User.builder()
                    .name("Apothecary Administrator")
                    .email("admin@apothecary.com")
                    .password(passwordEncoder.encode("Admin@123"))
                    .phone("+1-800-555-0199")
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
            logger.info("Default Admin initialized: admin@apothecary.com");
        }

        // Seed Customer user
        if (!userRepository.existsByEmail("customer@apothecary.com")) {
            User customer = User.builder()
                    .name("Jane Pharmacist Customer")
                    .email("customer@apothecary.com")
                    .password(passwordEncoder.encode("Customer@123"))
                    .phone("+1-800-555-0123")
                    .role(Role.CUSTOMER)
                    .build();
            userRepository.save(customer);
            logger.info("Default Customer initialized: customer@apothecary.com");
        }
    }
}
