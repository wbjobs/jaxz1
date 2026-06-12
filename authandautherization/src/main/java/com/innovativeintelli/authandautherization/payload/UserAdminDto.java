package com.innovativeintelli.authandautherization.payload;

import com.innovativeintelli.authandautherization.model.Role;
import com.innovativeintelli.authandautherization.model.User;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

public class UserAdminDto {
    private Long id;
    private String username;
    private String name;
    private String email;
    private List<String> roles;
    private Instant createdAt;

    public UserAdminDto() {

    }

    public UserAdminDto(Long id, String username, String name, String email, List<String> roles, Instant createdAt) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.email = email;
        this.roles = roles;
        this.createdAt = createdAt;
    }

    public static UserAdminDto from(User user) {
        List<String> roleNames = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toList());
        return new UserAdminDto(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getEmail(),
                roleNames,
                user.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
