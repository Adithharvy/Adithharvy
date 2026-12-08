package com.adith.reminder.auth;

import com.adith.reminder.common.ApiException;
import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder encoder;
    private final Clock clock;
    private final String dummyHash;
    public AuthService(UserRepository users, PasswordEncoder passwords, JwtEncoder encoder, Clock clock) {
        this.users = users; this.passwords = passwords; this.encoder = encoder; this.clock = clock;
        this.dummyHash = passwords.encode("dummy-password-for-timing-only");
    }
    public record Session(String token, String email, long expiresIn) {}
    @Transactional
    public Session register(String email, String password) {
        email = email.trim().toLowerCase(Locale.ROOT);
        if (users.findByEmail(email).isPresent()) throw new ApiException(HttpStatus.CONFLICT, "Email is already registered.");
        return token(users.save(new AppUser(email, passwords.encode(password))));
    }
    public Session login(String email, String password) {
        var user = users.findByEmail(email.trim().toLowerCase(Locale.ROOT));
        boolean matches = passwords.matches(password, user.map(AppUser::getPasswordHash).orElse(dummyHash));
        if (!matches || user.isEmpty()) throw new ApiException(HttpStatus.UNAUTHORIZED, "Incorrect email or password.");
        return token(user.get());
    }
    private Session token(AppUser user) {
        var now = clock.instant();
        var claims = JwtClaimsSet.builder().issuer("occasion-reminder").subject(user.getId().toString())
            .issuedAt(now).expiresAt(now.plus(8, ChronoUnit.HOURS)).build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return new Session(encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue(), user.getEmail(), 28800);
    }
}
