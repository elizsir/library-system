package org.elizsir.infrastructure.postgres.repositories;

import org.elizsir.infrastructure.postgres.entities.BookJPA;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BookJPARepository extends JpaRepository<BookJPA, UUID> { }