package com.adith.reminder.occasion;

import com.adith.reminder.common.ApiException;
import jakarta.validation.Validator;
import java.io.*;
import java.nio.charset.*;
import java.time.*;
import java.util.*;
import org.apache.commons.csv.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CsvImportService {
    private static final List<String> HEADERS = List.of("name", "type", "title", "date", "category", "notes");
    private final OccasionService service;
    private final PersonRepository people;
    private final Validator validator;
    private final Clock clock;
    public CsvImportService(OccasionService service, PersonRepository people, Validator validator, Clock clock) {
        this.service = service; this.people = people; this.validator = validator; this.clock = clock;
    }
    @Transactional
    public int importFile(UUID owner, MultipartFile file) {
        if (file.isEmpty() || file.getSize() > 1_000_000) throw bad("Provide a nonempty UTF-8 CSV up to 1 MB.");
        var inputs = new ArrayList<OccasionInput>();
        var decoder = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT);
        try (var reader = new PushbackReader(new InputStreamReader(file.getInputStream(), decoder), 1)) {
            int first = reader.read(); if (first != 0xFEFF && first != -1) reader.unread(first);
            try (var parser = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true)
                    .setTrim(true).setIgnoreEmptyLines(true).get().parse(reader)) {
                if (!parser.getHeaderNames().equals(HEADERS)) throw bad("CSV headers must be: " + String.join(",", HEADERS));
                for (var row : parser) {
                    if (inputs.size() == 500) throw bad("Import at most 500 rows at a time.");
                    try {
                        if (row.size() != HEADERS.size()) throw new IllegalArgumentException();
                        String dateText = row.get("date"); Integer year = null; int month; int day;
                        if (dateText.matches("--\\d{2}-\\d{2}")) {
                            var md = MonthDay.parse(dateText); month = md.getMonthValue(); day = md.getDayOfMonth();
                        } else {
                            if (!dateText.matches("\\d{4}-\\d{2}-\\d{2}")) throw new IllegalArgumentException();
                            var date = LocalDate.parse(dateText); year = date.getYear(); month = date.getMonthValue(); day = date.getDayOfMonth();
                        }
                        var input = new OccasionInput(null, row.get("name"), OccasionType.valueOf(row.get("type")),
                            row.get("title"), month, day, year, row.get("category"), row.get("notes"));
                        if (!validator.validate(input).isEmpty()) throw new IllegalArgumentException();
                        Recurrence.validate(input, LocalDate.now(clock)); inputs.add(input);
                    } catch (RuntimeException ex) { throw bad("Invalid CSV row " + (row.getRecordNumber() + 1) + ": check name, type, date and field lengths."); }
                }
            }
        } catch (IOException | UncheckedIOException e) { throw bad("Unable to read CSV. Use valid UTF-8 and quoted fields for commas/newlines."); }
        if (inputs.isEmpty()) throw bad("CSV contains no data rows.");
        // Validate every row first, then write all rows in the same transaction (all or nothing).
        var names = new HashMap<String, UUID>();
        for (var in : inputs) {
            var key = in.personName().toLowerCase(Locale.ROOT);
            UUID person = names.computeIfAbsent(key, k -> people.findFirstByUserIdAndNameIgnoreCase(owner, in.personName())
                .orElseGet(() -> people.save(new Person(owner, in.personName()))).getId());
            service.create(owner, new OccasionInput(person, null, in.type(), in.title(), in.month(), in.day(), in.year(), in.category(), in.notes()));
        }
        return inputs.size();
    }
    private ApiException bad(String message) { return new ApiException(HttpStatus.BAD_REQUEST, message); }
}
