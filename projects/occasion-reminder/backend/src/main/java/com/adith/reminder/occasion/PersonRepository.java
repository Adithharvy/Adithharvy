package com.adith.reminder.occasion;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PersonRepository extends JpaRepository<Person, UUID> {
    Optional<Person> findByIdAndUserId(UUID id, UUID userId);
    Page<Person> findByUserId(UUID userId, Pageable pageable);
    Optional<Person> findFirstByUserIdAndNameIgnoreCase(UUID userId, String name);
}
