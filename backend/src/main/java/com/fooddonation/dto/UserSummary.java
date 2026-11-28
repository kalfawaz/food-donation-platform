package com.fooddonation.dto;

import com.fooddonation.model.Role;
import com.fooddonation.model.User;

import java.time.LocalDateTime;

// PB-22: a user as the administrator sees it in the user list
public record UserSummary(Long userId, String name, String email, String phone, Role role,
                          boolean disabled, LocalDateTime createdAt) {

    public static UserSummary from(User u) {
        return new UserSummary(u.getUserId(), u.getName(), u.getEmail(), u.getPhone(), u.getRole(),
                u.isDisabled(), u.getCreatedAt());
    }
}
