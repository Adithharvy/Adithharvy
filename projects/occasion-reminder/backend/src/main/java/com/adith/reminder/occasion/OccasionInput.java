package com.adith.reminder.occasion;

import jakarta.validation.constraints.*;
import java.util.UUID;

public record OccasionInput(
    UUID personId, @Size(max = 120) String personName,
    @NotNull OccasionType type, @NotBlank @Size(max = 100) String title,
    @Min(1) @Max(12) int month, @Min(1) @Max(31) int day,
    @Min(1) @Max(9998) Integer year,
    @NotBlank @Size(max = 40) String category, @Size(max = 2000) String notes
) {}
