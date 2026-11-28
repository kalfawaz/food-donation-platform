package com.fooddonation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// PB-23: the administrator must give a reason when removing a listing
public record RemoveListingRequest(
        @NotBlank(message = "Please write the reason for removing this listing")
        @Size(max = 500, message = "The reason must be 500 characters or less")
        String reason
) {
}
