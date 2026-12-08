package com.adith.reminder.occasion;
import java.time.LocalDate;
import java.util.UUID;
public record OccasionView(UUID id, UUID personId, String personName, OccasionType type, String title,
    int month, int day, Integer year, String category, String notes, LocalDate nextDate, Integer years, long daysUntil) {}
