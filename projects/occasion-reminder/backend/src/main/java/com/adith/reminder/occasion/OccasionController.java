package com.adith.reminder.occasion;

import com.adith.reminder.common.PageResult;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController @RequestMapping("/api/occasions")
public class OccasionController {
    private final OccasionService service;
    private final CsvImportService csv;
    public OccasionController(OccasionService service, CsvImportService csv) { this.service = service; this.csv = csv; }
    @GetMapping PageResult<OccasionView> list(@AuthenticationPrincipal Jwt jwt,
        @RequestParam(required = false) LocalDate from, @RequestParam(required = false) LocalDate to,
        @RequestParam(defaultValue = "") String search, @RequestParam(defaultValue = "") String category,
        @RequestParam(required = false) Integer month, @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
        return service.list(owner(jwt), from, to, search, category, month, page, size);
    }
    @GetMapping("/{id}") OccasionView get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) { return service.get(owner(jwt), id); }
    @PostMapping ResponseEntity<OccasionView> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody OccasionInput input) {
        var result = service.create(owner(jwt), input);
        return ResponseEntity.created(URI.create("/api/occasions/" + result.id())).body(result);
    }
    @PutMapping("/{id}") OccasionView update(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody OccasionInput input) {
        return service.update(owner(jwt), id, input);
    }
    @DeleteMapping("/{id}") ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        service.delete(owner(jwt), id); return ResponseEntity.noContent().build();
    }
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Map<String, Integer> upload(@AuthenticationPrincipal Jwt jwt, @RequestPart("file") MultipartFile file) {
        return Map.of("imported", csv.importFile(owner(jwt), file));
    }
    static UUID owner(Jwt jwt) { return UUID.fromString(jwt.getSubject()); }
}
