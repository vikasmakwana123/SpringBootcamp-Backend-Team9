package com.vikasmakwana.studentplacementportal.admin.service;

import com.vikasmakwana.studentplacementportal.auth.entity.UserAccount;
import com.vikasmakwana.studentplacementportal.auth.entity.UserRole;
import com.vikasmakwana.studentplacementportal.auth.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminAccountBootstrapTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void createsAdminWithNormalizedEmailAndEncodedPassword() throws Exception {
        AdminAccountBootstrap bootstrap = new AdminAccountBootstrap(
                userAccountRepository,
                passwordEncoder,
                " ADMIN@example.com ",
                "admin-password",
                " Portal Admin "
        );
        when(userAccountRepository.findByEmail("admin@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("admin-password")).thenReturn("encoded-password");

        bootstrap.run(new DefaultApplicationArguments());

        ArgumentCaptor<UserAccount> accountCaptor = ArgumentCaptor.forClass(UserAccount.class);
        verify(userAccountRepository).save(accountCaptor.capture());
        UserAccount savedAccount = accountCaptor.getValue();
        assertEquals(UserRole.ADMIN, savedAccount.getRole());
        assertEquals("admin@example.com", savedAccount.getEmail());
        assertEquals("Portal Admin", savedAccount.getFullName());
        assertEquals("encoded-password", savedAccount.getPasswordHash());
    }

    @Test
    void doesNotReplaceAnExistingAdminPassword() throws Exception {
        UserAccount existingAdmin =
                new UserAccount("Portal Admin", "admin@example.com", "existing-hash", UserRole.ADMIN);
        AdminAccountBootstrap bootstrap = new AdminAccountBootstrap(
                userAccountRepository,
                passwordEncoder,
                "admin@example.com",
                "new-password",
                "Portal Admin"
        );
        when(userAccountRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(existingAdmin));

        bootstrap.run(new DefaultApplicationArguments());

        verify(userAccountRepository, never()).save(any(UserAccount.class));
        verify(passwordEncoder, never()).encode(any());
    }
}
