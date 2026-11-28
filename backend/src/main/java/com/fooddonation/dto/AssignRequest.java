package com.fooddonation.dto;

import jakarta.validation.constraints.NotNull;

// PB-15: which volunteer the administrator assigns
public record AssignRequest(
        @NotNull(message = "Please choose a volunteer") Long volunteerId
) {
}
