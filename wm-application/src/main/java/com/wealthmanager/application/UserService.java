package com.wealthmanager.application;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.User;
import com.wealthmanager.ports.UserRepositoryPort;
import java.time.Clock;
import java.time.Instant;

public class UserService {

    private final UserRepositoryPort userRepositoryPort;
    private final Clock clock;

    public UserService(UserRepositoryPort userRepositoryPort, Clock clock) {
        this.userRepositoryPort = userRepositoryPort;
        this.clock = clock;
    }

    public User createUser(String email, String displayName) {
        if (userRepositoryPort.findByEmail(email).isPresent()) {
            throw new ConflictException("User already exists with email: " + email);
        }

        Instant now = clock.instant();
        return userRepositoryPort.save(new User(null, email, displayName, now, now));
    }

    public User getUserByEmail(String email) {
        return userRepositoryPort
                .findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found: " + email));
    }
}
