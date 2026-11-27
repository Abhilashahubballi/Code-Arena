package com.codearena.config;

import com.codearena.domain.Role;
import com.codearena.domain.User;
import com.codearena.repo.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first admin from ADMIN_EMAIL / ADMIN_PASSWORD if that account doesn't exist yet. */
@Component
public class AdminBootstrap implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String email, password;

    public AdminBootstrap(UserRepository users, PasswordEncoder encoder,
                          @Value("${app.admin.email}") String email, @Value("${app.admin.password}") String password) {
        this.users = users; this.encoder = encoder; this.email = email; this.password = password;
    }

    @Override public void run(ApplicationArguments args) {
        if (email.isBlank() || password.length() < 12) return;
        if (users.existsByEmailIgnoreCase(email)) return;
        User u = new User();
        u.setName("Admin"); u.setEmail(email.toLowerCase()); u.setPasswordHash(encoder.encode(password)); u.setRole(Role.ADMIN);
        users.save(u);
        log.info("Created admin account {}", email);
    }
}
