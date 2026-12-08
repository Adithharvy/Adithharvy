package com.adith.reminder.occasion;

import jakarta.persistence.*;
import java.util.UUID;
import org.hibernate.annotations.BatchSize;

@Entity @Table(name = "people") @BatchSize(size = 100)
public class Person {
    @Id private UUID id;
    @Column(name = "user_id", nullable = false) private UUID userId;
    @Column(nullable = false, length = 120) private String name;
    protected Person() {}
    public Person(UUID userId, String name) { this.id = UUID.randomUUID(); this.userId = userId; this.name = name; }
    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getName() { return name; }
    public void rename(String name) { this.name = name; }
}
