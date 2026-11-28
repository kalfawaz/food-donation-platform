package com.fooddonation.dto;

import com.fooddonation.model.RequestStatus;
import jakarta.validation.constraints.NotNull;

// PB-12: the donor's answer to a request: APPROVED or REJECTED
public record DecisionDto(
        @NotNull(message = "Decision is required") RequestStatus decision
) {
}
