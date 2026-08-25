package org.elizsir.infrastructure.postgres.repositories;

import org.elizsir.infrastructure.postgres.entities.UserJPA;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserJPARepository extends JpaRepository<UserJPA, UUID> {
    Optional<UserJPA> findByName(String name);
}
