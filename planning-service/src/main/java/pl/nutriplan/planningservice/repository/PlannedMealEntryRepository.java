package pl.nutriplan.planningservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.nutriplan.planningservice.model.PlannedMealEntry;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Repository
public interface PlannedMealEntryRepository extends JpaRepository<PlannedMealEntry, UUID> {

    List<PlannedMealEntry> findByUserIdAndPlannedOnOrderByIdAsc(String userId, LocalDate plannedOn);

     Optional<PlannedMealEntry> findByIdAndUserId(UUID uuid, String userId);
          List<PlannedMealEntry> findByUserIdAndPlannedOnBetweenOrderByPlannedOnAscIdAsc (
             String id,
             LocalDate from,
             LocalDate to);

}
