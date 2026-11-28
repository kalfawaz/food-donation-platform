package com.fooddonation.service;

import com.fooddonation.dto.ProfileResponse;
import com.fooddonation.dto.UpdateProfileRequest;
import com.fooddonation.dto.UserSummary;
import com.fooddonation.exception.NotFoundException;
import com.fooddonation.exception.BadRequestException;
import com.fooddonation.model.Role;
import com.fooddonation.model.User;
import com.fooddonation.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(String email) {
        return ProfileResponse.from(findByEmail(email));
    }

    // PB-04: update my profile
    @Transactional
    public ProfileResponse updateProfile(String email, UpdateProfileRequest request) {
        User user = findByEmail(email);
        user.setName(request.name().trim());
        user.setPhone(request.phone());
        user.setAddress(request.address());
        // The licence number only makes sense for charities
        user.setLicenseNo(user.getRole() == Role.CHARITY ? request.licenseNo() : null);
        return ProfileResponse.from(userRepository.save(user));
    }

    // PB-22: all users (or one role) for the administrator
    @Transactional(readOnly = true)
    public List<UserSummary> listUsers(Role role) {
        List<User> users = role == null
                ? userRepository.findAllByOrderByCreatedAtDesc()
                : userRepository.findByRoleOrderByCreatedAtDesc(role);
        return users.stream().map(UserSummary::from).toList();
    }

    // PB-22: disable or enable an account (administrator accounts cannot be disabled)
    @Transactional
    public UserSummary setDisabled(Long userId, boolean disabled) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        if (user.getRole() == Role.ADMIN) {
            throw new BadRequestException("Administrator accounts cannot be disabled");
        }
        user.setDisabled(disabled);
        return UserSummary.from(userRepository.save(user));
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("User not found"));
    }
}
