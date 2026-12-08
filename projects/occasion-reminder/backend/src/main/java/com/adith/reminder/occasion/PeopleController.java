package com.adith.reminder.occasion;

import com.adith.reminder.common.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/people")
public class PeopleController {
    private final PersonService service;
    public PeopleController(PersonService service) { this.service = service; }
    public record PersonInput(@NotBlank @Size(max = 120) String name) {}
    @GetMapping PageResult<PersonView> list(@AuthenticationPrincipal Jwt jwt,
        @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "100") int size) {
        return service.list(OccasionController.owner(jwt), page, size);
    }
    @PostMapping ResponseEntity<PersonView> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PersonInput in) {
        var p = service.create(OccasionController.owner(jwt), in.name());
        return ResponseEntity.created(java.net.URI.create("/api/people/" + p.id())).body(p);
    }
    @PutMapping("/{id}") PersonView rename(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id, @Valid @RequestBody PersonInput in) {
        return service.rename(OccasionController.owner(jwt), id, in.name());
    }
    @DeleteMapping("/{id}") ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        service.delete(OccasionController.owner(jwt), id); return ResponseEntity.noContent().build();
    }
}
