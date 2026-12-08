package com.adith.reminder.occasion;

import com.adith.reminder.common.ApiException;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OccasionServiceTest {
    @Mock OccasionRepository occasions;
    @Mock PersonRepository people;
    @Mock OccasionQueries queries;
    private OccasionService service;
    private final UUID owner = UUID.randomUUID();
    @BeforeEach void setup() { service = new OccasionService(occasions, people, queries, Clock.fixed(Instant.parse("2026-12-28T00:00:00Z"), ZoneOffset.UTC)); }
    @Test void cannotReadAnotherUsersOccasion() {
        var id = UUID.randomUUID(); when(occasions.findOwned(id, owner)).thenReturn(Optional.empty());
        var ex = assertThrows(ApiException.class, () -> service.get(owner, id));
        assertEquals(404, ex.status().value());
    }
    @Test void cannotAttachAnOccasionToAnotherUsersPerson() {
        var personId = UUID.randomUUID(); when(people.findByIdAndUserId(personId, owner)).thenReturn(Optional.empty());
        var in = new OccasionInput(personId, null, OccasionType.BIRTHDAY, "Birthday", 1, 2, 2002, "Family", "");
        assertThrows(ApiException.class, () -> service.create(owner, in));
        verify(occasions, never()).save(any());
    }
    @Test void createReturnsDaysUntilAndAgeAcrossYearBoundary() {
        var person = new Person(owner, "Maya"); when(people.findByIdAndUserId(person.getId(), owner)).thenReturn(Optional.of(person));
        when(occasions.save(any())).thenAnswer(i -> i.getArgument(0));
        var out = service.create(owner, new OccasionInput(person.getId(), null, OccasionType.BIRTHDAY, "Birthday", 1, 2, 2002, "Family", "Book"));
        assertEquals(LocalDate.of(2027, 1, 2), out.nextDate()); assertEquals(5, out.daysUntil()); assertEquals(25, out.years());
    }
    @Test void invalidRangeAndOversizedPaginationNeverReachDatabase() {
        assertThrows(ApiException.class, () -> service.list(owner, null, null, "", "", null, 0, 101));
        assertThrows(ApiException.class, () -> service.list(owner, LocalDate.of(2026, 12, 28), LocalDate.of(2026, 12, 1), "", "", null, 0, 20));
        verifyNoInteractions(queries);
    }
}
