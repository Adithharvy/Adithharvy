package com.adith.reminder.occasion;

import com.adith.reminder.common.ApiException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.UUID;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.MockMultipartFile;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CsvImportServiceTest {
    static ValidatorFactory factory;
    OccasionService service = mock(OccasionService.class);
    PersonRepository people = mock(PersonRepository.class);
    CsvImportService importer;
    @BeforeAll static void open() { factory = Validation.buildDefaultValidatorFactory(); }
    @AfterAll static void close() { factory.close(); }
    @BeforeEach void setup() { importer = new CsvImportService(service, people, factory.getValidator(), Clock.fixed(Instant.parse("2026-12-08T00:00:00Z"), ZoneOffset.UTC)); }
    MockMultipartFile file(String text) { return new MockMultipartFile("file", "import.csv", "text/csv", text.getBytes(StandardCharsets.UTF_8)); }
    @Test void validatesEveryRowBeforeWritingAnyRows() {
        var csv = "name,type,title,date,category,notes\nMaya,BIRTHDAY,Birthday,2000-01-01,Friends,Book\nLeela,BIRTHDAY,Birthday,2001-02-29,Family,Tea\n";
        assertThrows(ApiException.class, () -> importer.importFile(UUID.randomUUID(), file(csv)));
        verifyNoInteractions(service, people);
    }
    @Test void malformedHeadersAndEmptyImportsAreRejected() {
        assertThrows(ApiException.class, () -> importer.importFile(UUID.randomUUID(), file("wrong,headers\nx,y\n")));
        assertThrows(ApiException.class, () -> importer.importFile(UUID.randomUUID(), file("name,type,title,date,category,notes\n")));
        verifyNoInteractions(service, people);
    }
    @Test void supportsBomQuotedNotesAndUnknownLeapYear() {
        var owner = UUID.randomUUID(); var person = new Person(owner, "Leela");
        when(people.findFirstByUserIdAndNameIgnoreCase(owner, "Leela")).thenReturn(java.util.Optional.of(person));
        int count = importer.importFile(owner, file("\uFEFFname,type,title,date,category,notes\nLeela,BIRTHDAY,Birthday,--02-29,Family,\"Tea, books\"\n"));
        assertEquals(1, count);
        verify(service).create(eq(owner), argThat(in -> in.year() == null && in.day() == 29 && in.notes().equals("Tea, books")));
    }
}
