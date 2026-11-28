package com.fooddonation.dto;

import com.fooddonation.model.Role;
import com.fooddonation.model.User;

// The logged-in user's own details (PB-04)
public record ProfileResponse(Long userId, String name, String email, String phone, Role role,
                              String address, String licenseNo) {

    public static ProfileResponse from(User u) {
        return new ProfileResponse(u.getUserId(), u.getName(), u.getEmail(), u.getPhone(), u.getRole(),
                u.getAddress(), u.getLicenseNo());
    }
}
