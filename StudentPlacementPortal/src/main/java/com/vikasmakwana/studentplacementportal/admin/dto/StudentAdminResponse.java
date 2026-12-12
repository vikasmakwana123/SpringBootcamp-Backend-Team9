package com.vikasmakwana.studentplacementportal.admin.dto;

import java.time.Instant;
import java.util.UUID;

public record StudentAdminResponse(
        UUID id,
        String fullName,
        String email,
        boolean enabled,
        Instant createdAt
) {
}
