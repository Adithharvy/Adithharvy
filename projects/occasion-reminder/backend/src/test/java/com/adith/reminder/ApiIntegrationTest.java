package com.adith.reminder;

import com.fasterxml.jackson.databind.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.*;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Requires real PostgreSQL. Enabled by CI, or ENABLE_DB_TESTS=true locally. */
@EnabledIfEnvironmentVariable(named = "ENABLE_DB_TESTS", matches = "true")
@SpringBootTest(properties = {
    "app.jwt-secret=integration-tests-only-32-byte-secret-do-not-deploy",
    "app.demo-enabled=false"
})
@AutoConfigureMockMvc
@Import(ApiIntegrationTest.FixedTime.class)
class ApiIntegrationTest {
    @TestConfiguration static class FixedTime {
        @Bean @Primary Clock fixedClock() { return Clock.fixed(Instant.parse("2026-12-28T00:00:00Z"), ZoneOffset.UTC); }
    }
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate jdbc;
    @BeforeEach void clearTestDatabase() {
        var database = jdbc.queryForObject("SELECT current_database()", String.class);
        if (database == null || !database.endsWith("_test"))
            throw new IllegalStateException("Integration tests require a disposable database whose name ends in _test");
        jdbc.update("DELETE FROM app_users");
    }
    String account(String email) throws Exception {
        var response = mvc.perform(post("/api/auth/register").contentType("application/json")
            .content(json.writeValueAsString(Map.of("email", email, "password", "Test-password-123"))))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.passwordHash").doesNotExist()).andReturn();
        return "Bearer " + json.readTree(response.getResponse().getContentAsString()).get("token").asText();
    }
    String payload(String name, int month, int day) throws Exception {
        return json.writeValueAsString(Map.of("personName", name, "type", "BIRTHDAY", "title", "Birthday", "month", month,
            "day", day, "year", 2000, "category", "Friends", "notes", "Tea, books"));
    }
    JsonNode create(String token, String name, int month, int day) throws Exception {
        var response = mvc.perform(post("/api/occasions").header("Authorization", token).contentType("application/json").content(payload(name, month, day)))
            .andExpect(status().isCreated()).andReturn();
        return json.readTree(response.getResponse().getContentAsString());
    }
    @Test void authenticationAndPasswordStorage() throws Exception {
        mvc.perform(get("/api/occasions")).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401));
        account("first@example.com");
        var hash = jdbc.queryForObject("SELECT password_hash FROM app_users", String.class);
        assertTrue(hash.startsWith("$2a$") || hash.startsWith("$2b$"));
        mvc.perform(post("/api/auth/register").contentType("application/json").content("{\"email\":\"FIRST@example.com\",\"password\":\"Test-password-123\"}"))
            .andExpect(status().isConflict());
        mvc.perform(post("/api/auth/login").contentType("application/json").content("{\"email\":\"first@example.com\",\"password\":\"wrong-password\"}"))
            .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").contentType("application/json").content("{\"email\":\"FIRST@example.com\",\"password\":\"Test-password-123\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.token").isString());
        mvc.perform(get("/api/occasions").header("Authorization", "Bearer invalid-token")).andExpect(status().isUnauthorized());
    }
    @Test void ownerIsolationCrudAndPersonOwnership() throws Exception {
        var first = account("first@example.com"); var second = account("second@example.com");
        var occasion = create(first, "Maya", 1, 2); String id = occasion.get("id").asText();
        mvc.perform(get("/api/occasions/" + id).header("Authorization", second)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/occasions/" + id).header("Authorization", second)).andExpect(status().isNotFound());
        var body = (com.fasterxml.jackson.databind.node.ObjectNode) json.readTree(payload("Maya", 1, 2));
        body.put("personId", occasion.get("personId").asText());
        mvc.perform(post("/api/occasions").header("Authorization", second).contentType("application/json").content(json.writeValueAsString(body)))
            .andExpect(status().isNotFound());
        body.put("notes", "Updated gift idea");
        mvc.perform(put("/api/occasions/" + id).header("Authorization", first).contentType("application/json").content(json.writeValueAsString(body)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.notes").value("Updated gift idea"));
        mvc.perform(get("/api/occasions").header("Authorization", second)).andExpect(jsonPath("$.totalElements").value(0));
        mvc.perform(delete("/api/occasions/" + id).header("Authorization", first)).andExpect(status().isNoContent());
        mvc.perform(get("/api/occasions/" + id).header("Authorization", first)).andExpect(status().isNotFound());
    }
    @Test void databaseSortsBeforePagingAndIncludesDayThirty() throws Exception {
        var token = account("dates@example.com");
        create(token, "Later", 1, 27); create(token, "Tomorrow", 12, 29); create(token, "Next year", 1, 2); create(token, "Today", 12, 28);
        mvc.perform(get("/api/occasions?from=2026-12-28&to=2027-01-27&size=2&page=0").header("Authorization", token))
            .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(4))
            .andExpect(jsonPath("$.items[0].personName").value("Today")).andExpect(jsonPath("$.items[1].personName").value("Tomorrow"));
        mvc.perform(get("/api/occasions?from=2026-12-28&to=2027-01-27&size=2&page=1").header("Authorization", token))
            .andExpect(jsonPath("$.items[0].nextDate").value("2027-01-02")).andExpect(jsonPath("$.items[1].nextDate").value("2027-01-27"));
        mvc.perform(get("/api/occasions?search=next&month=1&category=Friends").header("Authorization", token))
            .andExpect(jsonPath("$.totalElements").value(1));
    }
    @Test void postgresMatchesEveryJavaDateRuleVector() throws Exception {
        try (var stream = getClass().getResourceAsStream("/date-cases.csv")) {
            var lines = new String(Objects.requireNonNull(stream).readAllBytes(), StandardCharsets.UTF_8).lines().skip(1).toList();
            for (String row : lines) {
                var v = row.split(","); if (v[3].equals("ERROR")) continue;
                var actual = jdbc.queryForObject("SELECT next_occurrence(?, ?, ?::date)", LocalDate.class, Integer.parseInt(v[0]), Integer.parseInt(v[1]), v[2]);
                assertEquals(LocalDate.parse(v[3]), actual, row);
            }
        }
    }
    @Test void csvRoundTripAndAtomicFailure() throws Exception {
        var token = account("csv@example.com");
        String header = "name,type,title,date,category,notes\n";
        String good = "Leela,BIRTHDAY,Birthday,--02-29,Family,\"Tea, books\"\n";
        String bad = "Maya,BIRTHDAY,Birthday,2001-02-29,Friends,Invalid\n";
        mvc.perform(multipart("/api/occasions/import").file(new MockMultipartFile("file", "bad.csv", "text/csv", (header + good + bad).getBytes(StandardCharsets.UTF_8))).header("Authorization", token))
            .andExpect(status().isBadRequest());
        assertEquals(0, jdbc.queryForObject("SELECT count(*) FROM occasions", Integer.class));
        assertEquals(0, jdbc.queryForObject("SELECT count(*) FROM people", Integer.class));
        mvc.perform(multipart("/api/occasions/import").file(new MockMultipartFile("file", "good.csv", "text/csv", (header + good).getBytes(StandardCharsets.UTF_8))).header("Authorization", token))
            .andExpect(status().isOk()).andExpect(jsonPath("$.imported").value(1));
        mvc.perform(get("/api/occasions?from=2027-02-01&to=2027-02-28").header("Authorization", token))
            .andExpect(jsonPath("$.items[0].nextDate").value("2027-02-28")).andExpect(jsonPath("$.items[0].years").isEmpty());
    }
}
