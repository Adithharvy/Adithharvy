package com.adith.reminder.common;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
@RestController
public class HealthController {
    private final Clock clock;
    public HealthController(Clock clock) { this.clock = clock; }
    @GetMapping("/api/health") Map<String, Object> health() { return Map.of("status", "ok", "today", LocalDate.now(clock), "timezone", clock.getZone().toString()); }
}
