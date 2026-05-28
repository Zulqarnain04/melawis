package com.systemdesign.melawis.config;

import com.systemdesign.melawis.user.AccountStatus;
import com.systemdesign.melawis.user.User;
import com.systemdesign.melawis.user.UserRepository;
import com.systemdesign.melawis.user.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the first ADMIN account when the application starts.
 *
 * Safety:
 * - The admin email and password are read from environment variables.
 * - No password is hardcoded in Java code.
 * - If admin credentials are missing, the app will still run but no admin is created.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.initial-admin.name:}")
    private String initialAdminName;

    @Value("${app.initial-admin.email:}")
    private String initialAdminEmail;

    @Value("${app.initial-admin.password:}")
    private String initialAdminPassword;

    public DataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (isBlank(initialAdminEmail) || isBlank(initialAdminPassword)) {
            log.warn("Initial admin was not created because admin email/password environment variables are missing.");
            return;
        }

        if (userRepository.existsByEmail(initialAdminEmail)) {
            log.info("Initial admin already exists. Seeder skipped.");
            return;
        }

        String nameToUse = isBlank(initialAdminName) ? "System Admin" : initialAdminName;

        User admin = new User(
                nameToUse,
                initialAdminEmail,
                passwordEncoder.encode(initialAdminPassword),
                UserRole.ADMIN,
                null,
                null,
                AccountStatus.ACTIVE
        );

        userRepository.save(admin);

        log.info("Initial admin account created successfully.");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}