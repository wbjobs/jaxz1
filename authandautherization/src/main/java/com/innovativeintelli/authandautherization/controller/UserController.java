package com.innovativeintelli.authandautherization.controller;


import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.innovativeintelli.authandautherization.exception.AppException;
import com.innovativeintelli.authandautherization.model.User;
import com.innovativeintelli.authandautherization.payload.ApiResponse;
import com.innovativeintelli.authandautherization.payload.UpdateProfileRequest;
import com.innovativeintelli.authandautherization.payload.UserIdentityAvailability;
import com.innovativeintelli.authandautherization.payload.UserSummary;
import com.innovativeintelli.authandautherization.repository.UserRepository;
import com.innovativeintelli.authandautherization.security.CurrentUser;
import com.innovativeintelli.authandautherization.security.UserPrincipal;
import com.innovativeintelli.authandautherization.util.MessageConstants;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @GetMapping("/user/me")
    @PreAuthorize("hasRole('USER')")
    public UserSummary getCurrentUser(@CurrentUser UserPrincipal currentUser) {
        UserSummary userSummary = new UserSummary(currentUser.getId(), currentUser.getUsername(),
                currentUser.getName(), currentUser.getEmail());
        return userSummary;
    }

    @PutMapping("/user/profile")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> updateProfile(@CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody UpdateProfileRequest updateProfileRequest) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new AppException(MessageConstants.USER_NOT_FOUND));

        if (!user.getEmail().equals(updateProfileRequest.getEmail())
                && userRepository.existsByEmail(updateProfileRequest.getEmail())) {
            return new ResponseEntity<>(new ApiResponse(false, MessageConstants.EMAIL_ALREADY_EXIST),
                    HttpStatus.BAD_REQUEST);
        }

        user.setName(updateProfileRequest.getName());
        user.setEmail(updateProfileRequest.getEmail());

        User result = userRepository.save(user);

        UserSummary userSummary = new UserSummary(result.getId(), result.getUsername(), result.getName(),
                result.getEmail(), result.getCreatedAt(), result.getUpdatedAt());
        return ResponseEntity.ok(userSummary);
    }

    @GetMapping("/user/checkUsernameAvailability")
    public UserIdentityAvailability checkUsernameAvailability(@RequestParam(value = "username") String username) {
        Boolean isAvailable = !userRepository.existsByUsername(username);
        return new UserIdentityAvailability(isAvailable);
    }

    @GetMapping("/user/checkEmailAvailability")
    public UserIdentityAvailability checkEmailAvailability(@RequestParam(value = "email") String email) {
        Boolean isAvailable = !userRepository.existsByEmail(email);
        return new UserIdentityAvailability(isAvailable);
    }

}