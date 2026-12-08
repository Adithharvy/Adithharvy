package com.adith.reminder.occasion;

import com.adith.reminder.common.*;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @Transactional
public class PersonService {
    private final PersonRepository people;
    public PersonService(PersonRepository people) { this.people = people; }
    @Transactional(readOnly = true)
    public PageResult<PersonView> list(UUID owner, int page, int size) {
        if (page < 0 || page > 100000 || size < 1 || size > 100)
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid pagination.");
        var result = people.findByUserId(owner, PageRequest.of(page, size, Sort.by("name").and(Sort.by("id"))));
        return PageResult.of(result.map(PersonView::of).getContent(), page, size, result.getTotalElements());
    }
    public PersonView create(UUID owner, String name) {
        return PersonView.of(people.save(new Person(owner, name.trim())));
    }
    public PersonView rename(UUID owner, UUID id, String name) {
        var person = owned(owner, id); person.rename(name.trim()); return PersonView.of(person);
    }
    public void delete(UUID owner, UUID id) { people.delete(owned(owner, id)); }
    private Person owned(UUID owner, UUID id) {
        return people.findByIdAndUserId(id, owner)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Person not found."));
    }
}
