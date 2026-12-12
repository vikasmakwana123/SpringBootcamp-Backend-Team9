package com.vikasmakwana.studentplacementportal.auth.service;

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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerNormalizesEmailAndStoresOnlyEncodedPassword() {
        RegisterRequest request = new RegisterRequest(
                "Student Name", "  STUDENT@example.com ", "a-strong-password", UserRole.STUDENT);
        when(userAccountRepository.findByEmail("student@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("a-strong-password")).thenReturn("encoded-password");
        when(userAccountRepository.save(any(UserAccount.class))).thenAnswer(invocation -> {
            UserAccount account = invocation.getArgument(0);
            assertEquals("student@example.com", account.getEmail());
            assertEquals("encoded-password", account.getPasswordHash());
            return account;
        });
        when(jwtService.issue(any(UserAccount.class)))
                .thenReturn(new JwtService.IssuedToken("token", java.time.Instant.now().plusSeconds(60)));

        var response = authService.register(request);

        assertEquals("student@example.com", response.email());
        verify(passwordEncoder).encode("a-strong-password");
        verify(userAccountRepository).save(any(UserAccount.class));
    }

    @Test
    void registerRejectsExistingEmail() {
        when(userAccountRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(new UserAccount("Student", "student@example.com", "hash", UserRole.STUDENT)));

        assertThrows(EmailAlreadyRegisteredException.class, () -> authService.register(
                new RegisterRequest("Student", "student@example.com", "password123", UserRole.STUDENT)));
        verify(userAccountRepository, never()).save(any(UserAccount.class));
    }

    @Test
    void registerDoesNotAllowPublicAdminCreation() {
        assertThrows(AdminRegistrationNotAllowedException.class, () -> authService.register(
                new RegisterRequest("Admin", "admin@example.com", "password123", UserRole.ADMIN)));
        verify(userAccountRepository, never()).findByEmail(any());
    }

    @Test
    void registerRejectsPasswordExceedingBcryptByteLimit() {
        assertThrows(InvalidPasswordException.class, () -> authService.register(
                new RegisterRequest("Student", "student@example.com", "é".repeat(37), UserRole.STUDENT)));
        verify(userAccountRepository, never()).findByEmail(any());
    }

    @Test
    void loginUsesGenericErrorForIncorrectPassword() {
        UserAccount account = new UserAccount("Student", "student@example.com", "stored-hash", UserRole.STUDENT);
        when(userAccountRepository.findByEmail("student@example.com")).thenReturn(Optional.of(account));
        when(passwordEncoder.matches("wrong-password", "stored-hash")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(
                new LoginRequest("student@example.com", "wrong-password")));
    }

    @Test
    void loginRejectsDisabledAccountsBeforeCheckingPassword() {
        UserAccount account = new UserAccount("Student", "student@example.com", "stored-hash", UserRole.STUDENT);
        account.setEnabled(false);
        when(userAccountRepository.findByEmail("student@example.com")).thenReturn(Optional.of(account));

        assertThrows(AccountDisabledException.class, () -> authService.login(
                new LoginRequest("student@example.com", "correct-password")));
        verify(passwordEncoder, never()).matches(any(), any());
    }
}
