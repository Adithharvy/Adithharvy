package com.adith.reminder.occasion;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface OccasionRepository extends JpaRepository<Occasion, UUID> {
    @Query("select o from Occasion o join fetch o.person p where o.id = :id and p.userId = :owner")
    Optional<Occasion> findOwned(@Param("id") UUID id, @Param("owner") UUID owner);
}
