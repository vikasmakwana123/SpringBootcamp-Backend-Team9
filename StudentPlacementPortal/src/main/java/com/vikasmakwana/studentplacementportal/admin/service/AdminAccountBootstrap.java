package com.vikasmakwana.studentplacementportal.admin.service;

import com.vikasmakwana.studentplacementportal.auth.entity.UserAccount;
import com.vikasmakwana.studentplacementportal.auth.entity.UserRole;
import com.vikasmakwana.studentplacementportal.auth.repository.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Component
public class AdminAccountBootstrap implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(AdminAccountBootstrap.class);

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;
    private final String fullName;

    public AdminAccountBootstrap(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.email:}") String email,
            @Value("${app.admin.password:}") String password,
            @Value("${app.admin.full-name:Portal Admin}") String fullName
    ) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email.isBlank() && password.isBlank()) {
            logger.warn("Admin bootstrap is not configured; set ADMIN_EMAIL and ADMIN_PASSWORD to create an admin.");
            return;
        }
        if (email.isBlank() || password.isBlank()) {
            throw new IllegalStateException("ADMIN_EMAIL and ADMIN_PASSWORD must both be configured.");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("ADMIN_PASSWORD must be between 8 and 72 UTF-8 bytes.");
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        UserAccount existingAccount = userAccountRepository.findByEmail(normalizedEmail).orElse(null);
        if (existingAccount != null) {
            if (existingAccount.getRole() != UserRole.ADMIN) {
                throw new IllegalStateException("ADMIN_EMAIL is already assigned to a non-admin account.");
            }
            return;
        }

        userAccountRepository.save(new UserAccount(
                fullName.trim(),
                normalizedEmail,
                passwordEncoder.encode(password),
                UserRole.ADMIN
        ));
        logger.info("Bootstrapped the configured admin account.");
    }
}
