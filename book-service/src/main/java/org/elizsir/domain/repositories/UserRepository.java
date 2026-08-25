package org.elizsir.domain.repositories;

import org.elizsir.domain.entities.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(UUID id);
    Optional<User> findByName(String name);
    List<User> findAll();
}