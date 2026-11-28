package com.fooddonation.controller;

import com.fooddonation.dto.ProfileResponse;
import com.fooddonation.dto.UpdateProfileRequest;
import com.fooddonation.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Any logged-in user can see and edit their own profile
    @GetMapping("/me")
    public ProfileResponse me(Principal principal) {
        return userService.getProfile(principal.getName());
    }

    @PutMapping("/me")
    public ProfileResponse updateMe(@Valid @RequestBody UpdateProfileRequest request, Principal principal) {
        return userService.updateProfile(principal.getName(), request);
    }
}
