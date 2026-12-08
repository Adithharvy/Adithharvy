package com.adith.reminder.occasion;

import com.adith.reminder.common.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @Transactional
public class OccasionService {
    private final OccasionRepository occasions;
    private final PersonRepository people;
    private final OccasionQueries queries;
    private final Clock clock;
    public OccasionService(OccasionRepository occasions, PersonRepository people, OccasionQueries queries, Clock clock) {
        this.occasions = occasions; this.people = people; this.queries = queries; this.clock = clock;
    }
    public OccasionView create(UUID owner, OccasionInput input) {
        Recurrence.validate(input, LocalDate.now(clock));
        return view(occasions.save(new Occasion(resolvePerson(owner, input), input)));
    }
    public OccasionView update(UUID owner, UUID id, OccasionInput input) {
        var occasion = owned(owner, id);
        Recurrence.validate(input, LocalDate.now(clock));
        occasion.update(resolvePerson(owner, input), input);
        return view(occasion);
    }
    @Transactional(readOnly = true) public OccasionView get(UUID owner, UUID id) { return view(owned(owner, id)); }
    public void delete(UUID owner, UUID id) { occasions.delete(owned(owner, id)); }
    private Occasion owned(UUID owner, UUID id) {
        return occasions.findOwned(id, owner).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Occasion not found."));
    }
    private Person resolvePerson(UUID owner, OccasionInput input) {
        if (input.personId() == null) return people.save(new Person(owner, input.personName().trim()));
        return people.findByIdAndUserId(input.personId(), owner)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Person not found."));
    }
    @Transactional(readOnly = true)
    public PageResult<OccasionView> list(UUID owner, LocalDate from, LocalDate to, String search,
            String category, Integer month, int page, int size) {
        if (page < 0 || page > 100000 || size < 1 || size > 100 || (month != null && (month < 1 || month > 12))
            || search.length() > 120 || category.length() > 40)
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid pagination or filter. Size must be between 1 and 100.");
        var today = LocalDate.now(clock);
        if (from == null) from = today;
        // A bounded single recurrence window keeps each occasion represented once.
        if (from.getYear() < today.getYear() || from.getYear() > today.getYear() + 5
            || (to != null && (to.isBefore(from) || ChronoUnit.DAYS.between(from, to) > 365)))
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a range of at most 366 days within this year and the next five years.");
        return queries.list(owner, from, to, search.trim(), category.trim(), month, page, size, today);
    }
    private OccasionView view(Occasion o) {
        var today = LocalDate.now(clock); var next = Recurrence.next(o.getMonth(), o.getDay(), today);
        return new OccasionView(o.getId(), o.getPerson().getId(), o.getPerson().getName(), o.getType(), o.getTitle(),
            o.getMonth(), o.getDay(), o.getOriginalYear(), o.getCategory(), o.getNotes(), next,
            Recurrence.years(o.getOriginalYear(), next), ChronoUnit.DAYS.between(today, next));
    }
}
