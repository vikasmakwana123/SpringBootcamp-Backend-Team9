package com.vikasmakwana.studentplacementportal.auth.dto;

import com.vikasmakwana.studentplacementportal.auth.entity.UserRole;

import java.time.Instant;
import java.util.UUID;

public record AuthResponse(
        UUID userId,
        String fullName,
        String email,
        UserRole role,
        String tokenType,
        String accessToken,
        Instant expiresAt
) {
}
