package org.elizsir.domain.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.elizsir.domain.enums.UserRole;

import java.time.Instant;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class User {
    private String name;
    private UUID id;
    private UserRole userRole;
    private String passwordHash;
    private Instant createdAt;
    private boolean isDeleted;

    public User(String name, UserRole userRole, String passwordHash) {
        this.name = name;
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.isDeleted = false;
        this.userRole = userRole;
        this.passwordHash = passwordHash;
    }

    public void deleteUser(){
        isDeleted = true;
    }
}