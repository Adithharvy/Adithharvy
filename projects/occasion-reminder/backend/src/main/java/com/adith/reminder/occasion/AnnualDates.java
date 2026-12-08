package com.adith.reminder.occasion;

import java.time.LocalDate;
import java.time.MonthDay;
import java.time.YearMonth;

/** Dependency-free date policy, shared by all Java presentation and write paths. */
public final class AnnualDates {
    private AnnualDates() {}
    public static LocalDate inYear(int month, int day, int year) {
        MonthDay.of(month, day);
        var ym = YearMonth.of(year, month);
        return ym.atDay(Math.min(day, ym.lengthOfMonth()));
    }
    public static LocalDate next(int month, int day, LocalDate from) {
        var candidate = inYear(month, day, from.getYear());
        return candidate.isBefore(from) ? inYear(month, day, from.getYear() + 1) : candidate;
    }
    public static Integer years(Integer originalYear, LocalDate occurrence) {
        return originalYear == null ? null : occurrence.getYear() - originalYear;
    }
}
