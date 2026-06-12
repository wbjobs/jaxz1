package com.innovativeintelli.authandautherization.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.innovativeintelli.authandautherization.model.LoginAttempt;
import com.innovativeintelli.authandautherization.model.User;
import com.innovativeintelli.authandautherization.repository.LoginAttemptRepository;
import com.innovativeintelli.authandautherization.repository.UserRepository;
import com.innovativeintelli.authandautherization.util.AppConstants;

@Service
public class LoginAttemptService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LoginAttemptRepository loginAttemptRepository;

    public boolean isBlocked(String usernameOrEmail) {
        return findUser(usernameOrEmail)
                .flatMap(loginAttemptRepository::findByUser)
                .map(this::isLocked)
                .orElse(false);
    }

    public void loginFailed(String usernameOrEmail) {
        Optional<User> userOpt = findUser(usernameOrEmail);
        if (!userOpt.isPresent()) {
            return;
        }
        User user = userOpt.get();
        LoginAttempt attempt = loginAttemptRepository.findByUser(user)
                .orElseGet(() -> new LoginAttempt(user));

        // A previously expired lock resets the counter before this fresh attempt is recorded.
        if (attempt.getUnlockTime() != null && Instant.now().isAfter(attempt.getUnlockTime())) {
            attempt.setFailedAttempts(0);
            attempt.setUnlockTime(null);
        }

        attempt.setFailedAttempts(attempt.getFailedAttempts() + 1);

        if (attempt.getFailedAttempts() >= AppConstants.MAX_LOGIN_ATTEMPTS) {
            attempt.setUnlockTime(Instant.now().plus(AppConstants.LOGIN_LOCK_DURATION_MINUTES, ChronoUnit.MINUTES));
        }

        loginAttemptRepository.save(attempt);
    }

    public void loginSucceeded(String usernameOrEmail) {
        findUser(usernameOrEmail)
                .flatMap(loginAttemptRepository::findByUser)
                .ifPresent(attempt -> {
                    attempt.setFailedAttempts(0);
                    attempt.setUnlockTime(null);
                    loginAttemptRepository.save(attempt);
                });
    }

    private Optional<User> findUser(String usernameOrEmail) {
        return userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail);
    }

    private boolean isLocked(LoginAttempt attempt) {
        return attempt.getUnlockTime() != null && Instant.now().isBefore(attempt.getUnlockTime());
    }
}
