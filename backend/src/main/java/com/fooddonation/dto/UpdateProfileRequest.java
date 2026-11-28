package com.fooddonation.dto;

import jakarta.validation.constraints.NotBlank;

// Fields a user can change on the profile page. Email and role cannot be changed.
public record UpdateProfileRequest(
        @NotBlank(message = "Name is required") String name,
        String phone,
        String address,
        String licenseNo
) {
}
