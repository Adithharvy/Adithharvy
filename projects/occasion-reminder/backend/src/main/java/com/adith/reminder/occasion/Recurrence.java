package com.adith.reminder.occasion;

import com.adith.reminder.common.ApiException;
import java.time.*;
import org.springframework.http.HttpStatus;

/** Pure date rules; PostgreSQL functions in V1 implement the same rule for sorting/pagination. */
public final class Recurrence {
    private Recurrence() {}
    public static LocalDate inYear(int month, int day, int year) {
        return AnnualDates.inYear(month, day, year);
    }
    public static LocalDate next(int month, int day, LocalDate from) {
        return AnnualDates.next(month, day, from);
    }
    public static Integer years(Integer originalYear, LocalDate occurrence) {
        return AnnualDates.years(originalYear, occurrence);
    }
    public static void validate(OccasionInput input, LocalDate today) {
        try {
            MonthDay.of(input.month(), input.day());
            if (input.year() != null && LocalDate.of(input.year(), input.month(), input.day()).isAfter(today))
                throw new ApiException(HttpStatus.BAD_REQUEST, "The original date cannot be in the future. Leave the year blank if unknown.");
        } catch (DateTimeException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This is not a valid calendar date.");
        }
        if (input.personId() == null && (input.personName() == null || input.personName().isBlank()))
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a person or enter a new person's name.");
    }
}
