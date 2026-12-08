package com.adith.reminder.occasion;

import com.adith.reminder.common.PageResult;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.springframework.jdbc.core.namedparam.*;
import org.springframework.stereotype.Repository;

/** Computes dates in SQL before applying LIMIT, so paging never corrupts chronological order. */
@Repository
public class OccasionQueries {
    private final NamedParameterJdbcTemplate jdbc;
    public OccasionQueries(NamedParameterJdbcTemplate jdbc) { this.jdbc = jdbc; }
    public PageResult<OccasionView> list(UUID owner, LocalDate from, LocalDate to, String search,
            String category, Integer month, int page, int size, LocalDate today) {
        var args = new MapSqlParameterSource().addValue("owner", owner).addValue("from", from)
            .addValue("limit", size).addValue("offset", (long) page * size);
        var where = new StringBuilder(" FROM occasions o JOIN people p ON p.id = o.person_id WHERE p.user_id = :owner ");
        if (to != null) { where.append(" AND next_occurrence(o.month, o.day, :from) <= :to "); args.addValue("to", to); }
        if (!search.isBlank()) {
            where.append(" AND (position(:search in lower(p.name)) > 0 OR position(:search in lower(o.title)) > 0 OR position(:search in lower(o.notes)) > 0) ");
            args.addValue("search", search.toLowerCase(Locale.ROOT));
        }
        if (!category.isBlank()) { where.append(" AND o.category = :category "); args.addValue("category", category); }
        if (month != null) { where.append(" AND o.month = :month "); args.addValue("month", month); }
        long count = Objects.requireNonNull(jdbc.queryForObject("SELECT count(*)" + where, args, Long.class));
        String sql = "SELECT o.*, p.name AS person_name, next_occurrence(o.month, o.day, :from) AS next_date" + where
            + " ORDER BY next_date, lower(p.name), o.id LIMIT :limit OFFSET :offset";
        return PageResult.of(jdbc.query(sql, args, (rs, row) -> view(rs, today)), page, size, count);
    }
    private OccasionView view(ResultSet r, LocalDate today) throws SQLException {
        var next = r.getDate("next_date").toLocalDate();
        var year = (Integer) r.getObject("original_year");
        return new OccasionView(r.getObject("id", UUID.class), r.getObject("person_id", UUID.class),
            r.getString("person_name"), OccasionType.valueOf(r.getString("type")), r.getString("title"),
            r.getInt("month"), r.getInt("day"), year, r.getString("category"), r.getString("notes"),
            next, Recurrence.years(year, next), ChronoUnit.DAYS.between(today, next));
    }
}
