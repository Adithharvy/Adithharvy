package com.adith.reminder.occasion;
import java.util.UUID;
public record PersonView(UUID id, String name) {
    static PersonView of(Person p) { return new PersonView(p.getId(), p.getName()); }
}
