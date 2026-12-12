package com.vikasmakwana.studentplacementportal.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectCompanyRequest(
        @NotBlank @Size(max = 255) String reason
) {
}
