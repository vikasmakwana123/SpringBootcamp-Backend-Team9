package com.vikasmakwana.studentplacementportal.admin.dto;

import jakarta.validation.constraints.NotNull;

public record StudentEnabledRequest(@NotNull Boolean enabled) {
}
