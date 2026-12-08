package com.adith.reminder;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ReminderApplication {
    public static void main(String[] args) { SpringApplication.run(ReminderApplication.class, args); }
    @Bean Clock clock(@Value("${app.timezone}") String zone) { return Clock.system(ZoneId.of(zone)); }
}
