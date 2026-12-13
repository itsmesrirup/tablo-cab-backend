package com.dass.cabreservation.tablo_cab_backend;

import com.dass.cabreservation.tablo_cab_backend.model.Role;
import com.dass.cabreservation.tablo_cab_backend.model.User;
import com.dass.cabreservation.tablo_cab_backend.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class TabloCabBackendApplication {

    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    public static void main(String[] args) {
        SpringApplication.run(TabloCabBackendApplication.class, args);
    }

    // This runs automatically every time your backend starts up!
    @PostConstruct
    public void seedSuperAdmin() {
        String adminEmail = "admin@tabloapp.fr";
        String plainPassword = "Welcome123!";

        User existingAdmin = userRepository.findByEmail(adminEmail).orElse(null);
        if (existingAdmin == null) {
            User admin = User.builder()
                    .email(adminEmail)
                    .password(passwordEncoder.encode(plainPassword))
                    .role(Role.SUPER_ADMIN)
                    .company(null)
                    .build();
            userRepository.save(admin);
            System.out.println(">>> SUCCESS: Super Admin seeded automatically!");
        } else {
            // Optional: Force update password to ensure it matches
            existingAdmin.setPassword(passwordEncoder.encode(plainPassword));
            userRepository.save(existingAdmin);
            System.out.println(">>> SUCCESS: Super Admin password re-synced!");
        }
    }
}