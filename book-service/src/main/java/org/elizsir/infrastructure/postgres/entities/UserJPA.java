package org.elizsir.infrastructure.postgres.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.elizsir.domain.enums.UserRole;
import org.hibernate.annotations.Where;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
@Where(clause = "is_deleted = false")
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class UserJPA {
    @Column(name = "name", nullable = false)
    private String name;

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "user_role", nullable = false)
    @Enumerated(EnumType.STRING)
    private UserRole userRole;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "is_deleted", nullable = false)
    private boolean isDeleted;
}