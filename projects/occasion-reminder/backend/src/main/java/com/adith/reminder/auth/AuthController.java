package com.adith.reminder.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth) { this.auth = auth; }
    // BCrypt accepts at most 72 bytes. ASCII-only passwords keep this bound unambiguous.
    public record Credentials(@NotBlank @Email @Size(max = 254) String email,
        @NotNull @Size(min = 10, max = 72) @Pattern(regexp = "[\\x20-\\x7E]+", message = "Use 10–72 printable ASCII characters") String password) {}
    @PostMapping("/register") ResponseEntity<AuthService.Session> register(@Valid @RequestBody Credentials c) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auth.register(c.email(), c.password()));
    }
    @PostMapping("/login") AuthService.Session login(@Valid @RequestBody Credentials c) { return auth.login(c.email(), c.password()); }
}
