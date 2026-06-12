package com.innovativeintelli.authandautherization.controller;


import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.innovativeintelli.authandautherization.exception.BadRequestException;
import com.innovativeintelli.authandautherization.model.User;
import com.innovativeintelli.authandautherization.payload.AdminUserResponse;
import com.innovativeintelli.authandautherization.payload.PagedResponse;
import com.innovativeintelli.authandautherization.payload.UserIdentityAvailability;
import com.innovativeintelli.authandautherization.payload.UserSummary;
import com.innovativeintelli.authandautherization.repository.UserRepository;
import com.innovativeintelli.authandautherization.security.CurrentUser;
import com.innovativeintelli.authandautherization.security.UserPrincipal;
import com.innovativeintelli.authandautherization.util.AppConstants;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @GetMapping("/user/me")
    @PreAuthorize("hasRole('USER')")
    public UserSummary getCurrentUser(@CurrentUser UserPrincipal currentUser) {
        UserSummary userSummary = new UserSummary(currentUser.getId(), currentUser.getUsername(), currentUser.getName());
        return userSummary;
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

    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public PagedResponse<AdminUserResponse> getUsers(
            @RequestParam(value = "page", defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(value = "size", defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(value = "keyword", required = false) String keyword) {

        if (page < 0) {
            throw new BadRequestException("Page number cannot be less than zero.");
        }
        if (size > AppConstants.MAX_PAGE_SIZE) {
            throw new BadRequestException("Page size must not be greater than " + AppConstants.MAX_PAGE_SIZE);
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<User> users;
        if (keyword == null || keyword.trim().isEmpty()) {
            users = userRepository.findAll(pageable);
        } else {
            String term = keyword.trim();
            users = userRepository.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(term, term, pageable);
        }

        List<AdminUserResponse> content = users.getContent().stream()
                .map(user -> new AdminUserResponse(user.getId(), user.getName(), user.getUsername(), user.getEmail()))
                .collect(Collectors.toList());

        return new PagedResponse<>(content, users.getNumber(), users.getSize(),
                users.getTotalElements(), users.getTotalPages(), users.isLast());
    }

}