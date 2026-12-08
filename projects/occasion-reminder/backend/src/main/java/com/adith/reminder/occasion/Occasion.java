package com.adith.reminder.occasion;

import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name = "occasions")
public class Occasion {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "person_id") private Person person;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private OccasionType type;
    @Column(nullable = false, length = 100) private String title;
    @Column(nullable = false) private int month;
    @Column(nullable = false) private int day;
    @Column(name = "original_year") private Integer originalYear;
    @Column(nullable = false, length = 40) private String category;
    @Column(nullable = false, length = 2000) private String notes;
    protected Occasion() {}
    public Occasion(Person person, OccasionInput input) { this.id = UUID.randomUUID(); update(person, input); }
    public void update(Person person, OccasionInput in) {
        this.person = person; this.type = in.type(); this.title = in.title().trim();
        this.month = in.month(); this.day = in.day(); this.originalYear = in.year();
        this.category = in.category().trim(); this.notes = in.notes() == null ? "" : in.notes().trim();
    }
    public UUID getId() { return id; }
    public Person getPerson() { return person; }
    public OccasionType getType() { return type; }
    public String getTitle() { return title; }
    public int getMonth() { return month; }
    public int getDay() { return day; }
    public Integer getOriginalYear() { return originalYear; }
    public String getCategory() { return category; }
    public String getNotes() { return notes; }
}
