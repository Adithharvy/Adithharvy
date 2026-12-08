package com.adith.reminder;

import com.adith.reminder.auth.*;
import com.adith.reminder.occasion.*;
import java.time.*;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Explicitly opt-in sample data. No credentials or sample users in production migrations. */
@Component @ConditionalOnProperty(name = "app.demo-enabled", havingValue = "true")
public class DemoData implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final OccasionService occasions;
    private final Clock clock;
    private final String password;
    public DemoData(UserRepository users, PasswordEncoder passwords, OccasionService occasions, Clock clock,
        @Value("${app.demo-password}") String password) {
        this.users = users; this.passwords = passwords; this.occasions = occasions; this.clock = clock; this.password = password;
    }
    @Override @Transactional public void run(String... args) {
        if (!password.matches("[\\x20-\\x7E]{10,72}")) throw new IllegalStateException("Set DEMO_PASSWORD to 10–72 printable ASCII characters or disable DEMO_ENABLED");
        if (users.findByEmail("demo@occasio.local").isPresent()) return;
        var user = users.save(new AppUser("demo@occasio.local", passwords.encode(password)));
        var today = LocalDate.now(clock);
        seed(user.getId(), "Maya Thomas", OccasionType.BIRTHDAY, "Birthday", today.minusYears(24), "Friends", "Gift idea: a sketchbook and her favourite tea.");
        seed(user.getId(), "Rohan & Asha", OccasionType.ANNIVERSARY, "Wedding anniversary", today.plusDays(3).minusYears(7), "Family", "Book their favourite restaurant.");
        seed(user.getId(), "Neha Patel", OccasionType.BIRTHDAY, "Birthday", today.plusDays(12).minusYears(23), "Work", "A coffee and a handwritten note.");
        occasions.create(user.getId(), new OccasionInput(null, "Leela Menon", OccasionType.BIRTHDAY, "Birthday", 2, 29, 2000, "Family", "Leap-day birthday: 28 February in non-leap years."));
        occasions.create(user.getId(), new OccasionInput(null, "Arun Nair", OccasionType.CUSTOM, "Friendship day", today.plusDays(20).getMonthValue(), today.plusDays(20).getDayOfMonth(), null, "Friends", "Plan a beach catch-up."));
    }
    private void seed(UUID owner, String name, OccasionType type, String title, LocalDate original, String category, String notes) {
        occasions.create(owner, new OccasionInput(null, name, type, title, original.getMonthValue(), original.getDayOfMonth(), original.getYear(), category, notes));
    }
}
