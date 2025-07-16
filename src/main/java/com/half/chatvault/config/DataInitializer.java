package com.half.chatvault.config;

import com.half.chatvault.model.Message;
import com.half.chatvault.model.User;
import com.half.chatvault.model.enums.RoleName;
import com.half.chatvault.repository.MessageRepository;
import com.half.chatvault.repository.UserRepository;
import com.half.chatvault.service.RoleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleService roleService;

    public DataInitializer(MessageRepository messageRepository, 
                          UserRepository userRepository, 
                          PasswordEncoder passwordEncoder,
                          RoleService roleService) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleService = roleService;
    }

    @Override
    public void run(String... args) {
        try {
            // Initialize default roles
            roleService.initializeRoles();
            log.info("Default roles initialized successfully");
            
            // Create default admin user if not exists
            if (!userRepository.existsByUsernameOrEmail("admin", "admin@example.com")) {
                User admin = new User();
                admin.setName("System Administrator");
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setEmail("admin@example.com");
                admin.setDisplayName("Administrator");
                
                // Assign admin role
                admin = userRepository.save(admin);
                roleService.assignUserRoles(admin.getId(), Set.of(RoleName.ROLE_ADMIN));
                
                log.info("Default admin user created with username: admin and password: admin123");
            }
            
            // Create default regular user if not exists
            if (!userRepository.existsByUsernameOrEmail("user", "user@example.com")) {
                User user = new User();
                user.setName("Regular User");
                user.setUsername("user");
                user.setPassword(passwordEncoder.encode("user123"));
                user.setEmail("user@example.com");
                user.setDisplayName("Regular User");
                
                // Assign user role
                user = userRepository.save(user);
                roleService.assignUserRoles(user.getId(), Set.of(RoleName.ROLE_USER));
                
                log.info("Default regular user created with username: user and password: user123");
            }
            
            // Clear existing messages
            messageRepository.deleteAll();

            // Add some sample messages
            messageRepository.save(new Message("Hello, World!", "system"));
            messageRepository.save(new Message("Welcome to ChatVault!", "admin"));
            messageRepository.save(new Message("This is a test message", "user1"));
            
        } catch (Exception e) {
            log.error("Error during data initialization: {}", e.getMessage(), e);
        }
    }
}
