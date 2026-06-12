package com.innovativeintelli.authandautherization.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.innovativeintelli.authandautherization.model.RefreshToken;
import com.innovativeintelli.authandautherization.model.User;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    Optional<RefreshToken> findByUser(User user);
}
