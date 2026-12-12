package com.vikasmakwana.studentplacementportal.auth.service;

import com.vikasmakwana.studentplacementportal.auth.dto.AuthResponse;
import com.vikasmakwana.studentplacementportal.auth.dto.LoginRequest;
import com.vikasmakwana.studentplacementportal.auth.dto.RegisterRequest;
import com.vikasmakwana.studentplacementportal.auth.entity.UserAccount;
import com.vikasmakwana.studentplacementportal.auth.entity.UserRole;
import com.vikasmakwana.studentplacementportal.auth.repository.UserAccountRepository;
import com.vikasmakwana.studentplacementportal.exception.AdminRegistrationNotAllowedException;
import com.vikasmakwana.studentplacementportal.exception.AccountDisabledException;
import com.vikasmakwana.studentplacementportal.exception.EmailAlreadyRegisteredException;
import com.vikasmakwana.studentplacementportal.exception.InvalidCredentialsException;
import com.vikasmakwana.studentplacementportal.exception.InvalidPasswordException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (request.role() == UserRole.ADMIN) {
            throw new AdminRegistrationNotAllowedException();
        }
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidPasswordException();
        }

        String email = normalizeEmail(request.email());
        if (userAccountRepository.findByEmail(email).isPresent()) {
            throw new EmailAlreadyRegisteredException();
        }

        UserAccount account = new UserAccount(
                request.fullName().trim(),
                email,
                passwordEncoder.encode(request.password()),
                request.role()
        );
        UserAccount savedAccount = userAccountRepository.save(account);
        return createResponse(savedAccount);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidCredentialsException();
        }
        String email = normalizeEmail(request.email());
        UserAccount account = userAccountRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);
        if (!account.isEnabled()) {
            throw new AccountDisabledException();
        }
        if (!passwordEncoder.matches(request.password(), account.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        return createResponse(account);
    }

    private AuthResponse createResponse(UserAccount account) {
        JwtService.IssuedToken token = jwtService.issue(account);
        return new AuthResponse(
                account.getId(),
                account.getFullName(),
                account.getEmail(),
                account.getRole(),
                "Bearer",
                token.value(),
                token.expiresAt()
        );
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
