package com.vikasmakwana.studentplacementportal.auth.service;

import com.vikasmakwana.studentplacementportal.auth.entity.UserAccount;
import com.vikasmakwana.studentplacementportal.auth.entity.UserRole;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(
            Base64.getEncoder().encodeToString(new byte[]{
                    0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15,
                    16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31
            }),
            Duration.ofMinutes(30)
    );

    @Test
    void issuedTokenContainsAccountIdentityAndRole() {
        UUID userId = UUID.randomUUID();
        UserAccount account = mock(UserAccount.class);
        when(account.getId()).thenReturn(userId);
        when(account.getEmail()).thenReturn("student@example.com");
        when(account.getRole()).thenReturn(UserRole.STUDENT);

        JwtService.IssuedToken issuedToken = jwtService.issue(account);
        JwtService.TokenIdentity identity = jwtService.parse(issuedToken.value());

        assertEquals(userId, identity.userId());
        assertEquals("student@example.com", identity.email());
        assertEquals(UserRole.STUDENT, identity.role());
        assertEquals("student@example.com", identity.getName());
    }

    @Test
    void parseRejectsTamperedToken() {
        UserAccount account = mock(UserAccount.class);
        when(account.getId()).thenReturn(UUID.randomUUID());
        when(account.getEmail()).thenReturn("student@example.com");
        when(account.getRole()).thenReturn(UserRole.STUDENT);
        String token = jwtService.issue(account).value();
        String[] segments = token.split("\\.");
        String signature = segments[2];
        segments[2] = (signature.startsWith("A") ? "B" : "A") + signature.substring(1);
        String tamperedToken = String.join(".", segments);

        assertThrows(JwtException.class, () -> jwtService.parse(tamperedToken));
    }
}
