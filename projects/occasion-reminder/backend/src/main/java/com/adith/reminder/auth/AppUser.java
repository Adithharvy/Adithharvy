package com.adith.reminder.auth;

import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name = "app_users")
public class AppUser {
    @Id private UUID id;
    @Column(nullable = false, unique = true, length = 254) private String email;
    @Column(name = "password_hash", nullable = false, length = 100) private String passwordHash;
    protected AppUser() {}
    public AppUser(String email, String passwordHash) {
        this.id = UUID.randomUUID(); this.email = email; this.passwordHash = passwordHash;
    }
    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
}
