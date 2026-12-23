package com.votesphere.config;

import com.votesphere.entity.User;
import com.votesphere.repository.UserRepository;
import com.votesphere.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first admin account. */
@Component
public class AdminInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public AdminInitializer(UserRepository users, PasswordEncoder encoder,
                            @Value("${app.admin.email}") String email,
                            @Value("${app.admin.password}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (users.existsByRole(User.Role.ADMIN)) {
            return;
        }
        if (email.isBlank() || password.length() < 8) {
            log.warn("No admin account. Set ADMIN_EMAIL and ADMIN_PASSWORD (8+ characters), then restart.");
            return;
        }
        users.save(new User("Administrator", UserService.normalizeEmail(email),
                encoder.encode(password), User.Role.ADMIN, true));
        log.info("Admin account created");
    }
}
