package pl.nutriplan.planningservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.nutriplan.planningservice.model.PantryItem;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PantryItemRepository extends JpaRepository<PantryItem, UUID> {
    Optional<PantryItem> findByUserIdAndFoodProductId(String userId, UUID foodProductId);
    List<PantryItem> findByUserIdOrderByFoodProductNameAsc(String userId);

}
