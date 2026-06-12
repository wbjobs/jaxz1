package com.innovativeintelli.authandautherization.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.innovativeintelli.authandautherization.model.LoginAttempt;
import com.innovativeintelli.authandautherization.model.User;

public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {
	Optional<LoginAttempt> findByUser(User user);
}
