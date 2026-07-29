package com.wealthmanager.ports;

import com.wealthmanager.domain.User;
import java.util.Optional;

public interface UserRepositoryPort {

    User save(User user);

    Optional<User> findById(Long id);

    Optional<User> findByEmail(String email);
}
