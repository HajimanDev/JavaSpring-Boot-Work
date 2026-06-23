package com.example.demo.config;

import com.example.demo.model.RoleModel;
import com.example.demo.model.UserModel;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (roleRepository.count() == 0) {
            RoleModel adminRole = new RoleModel("ADMIN");
            RoleModel userRole = new RoleModel("USER");
            roleRepository.save(adminRole);
            roleRepository.save(userRole);
            System.out.println("Роли созданы: ADMIN, USER");
        }

        if (userRepository.count() == 0) {
            RoleModel adminRole = roleRepository.findByNameIgnoreCase("ADMIN")
                    .orElseThrow(() -> new RuntimeException("Роль ADMIN не найдена"));

            UserModel admin = new UserModel();
            admin.setEmail("admin@example.com");
            admin.setUserName("admin");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setRole(adminRole);
            admin.setCreatedAt(LocalDateTime.now());
            admin.setAvatarUrl("https://default-avatar.url/admin.jpg");

            userRepository.save(admin);
            System.out.println("Админ создан: admin@example.com / admin123");
        }
    }
}