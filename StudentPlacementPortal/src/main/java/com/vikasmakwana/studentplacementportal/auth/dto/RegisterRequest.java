package com.vikasmakwana.studentplacementportal.auth.dto;

import com.vikasmakwana.studentplacementportal.auth.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Email @Size(max = 320) String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotNull UserRole role,
        @Size(max = 40) String rollNumber,
        @Size(max = 80) String branch,
        Double cgpa,
        Integer backlogs,
        Integer gradYear
) {
    public RegisterRequest(String fullName, String email, String password, UserRole role) {
        this(fullName, email, password, role, null, null, null, null, null);
    }
}
