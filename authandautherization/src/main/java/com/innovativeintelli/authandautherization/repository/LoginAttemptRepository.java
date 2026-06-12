package com.innovativeintelli.authandautherization.repository;

import com.innovativeintelli.authandautherization.model.LoginAttempt;
import com.innovativeintelli.authandautherization.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {
    Optional<LoginAttempt> findByUser(User user);
}
