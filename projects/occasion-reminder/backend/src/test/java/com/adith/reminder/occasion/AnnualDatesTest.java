package com.adith.reminder.occasion;

import java.time.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import static org.junit.jupiter.api.Assertions.*;

class AnnualDatesTest {
    @ParameterizedTest @CsvFileSource(resources = "/date-cases.csv", numLinesToSkip = 1)
    void handlesYearBoundariesLeapDaysAndInvalidDates(int month, int day, String from, String expected) {
        if (expected.equals("ERROR")) assertThrows(DateTimeException.class, () -> AnnualDates.next(month, day, LocalDate.parse(from)));
        else assertEquals(LocalDate.parse(expected), AnnualDates.next(month, day, LocalDate.parse(from)));
    }
    @Test void calculatesYearsAtTheUpcomingOccurrenceRatherThanAtToday() {
        var next = AnnualDates.next(1, 2, LocalDate.of(2026, 12, 28));
        assertEquals(25, AnnualDates.years(2002, next));
    }
    @Test void unknownYearsStayUnknown() { assertNull(AnnualDates.years(null, LocalDate.of(2027, 1, 2))); }
    @Test void rejectsImpossibleKnownLeapDayAndFutureOriginalDate() {
        var invalid = new OccasionInput(null, "Maya", OccasionType.BIRTHDAY, "Birthday", 2, 29, 2001, "Friends", "");
        assertThrows(com.adith.reminder.common.ApiException.class, () -> Recurrence.validate(invalid, LocalDate.of(2026, 12, 8)));
        var future = new OccasionInput(null, "Maya", OccasionType.BIRTHDAY, "Birthday", 12, 20, 2026, "Friends", "");
        assertThrows(com.adith.reminder.common.ApiException.class, () -> Recurrence.validate(future, LocalDate.of(2026, 12, 8)));
    }
}
