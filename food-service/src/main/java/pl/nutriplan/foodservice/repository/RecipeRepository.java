package pl.nutriplan.foodservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.nutriplan.foodservice.model.Recipe;

import java.util.List;
import java.util.UUID;
@Repository
public interface RecipeRepository extends JpaRepository<Recipe, UUID> {

    List<Recipe> findAllByOrderByNameAscIdAsc();
}