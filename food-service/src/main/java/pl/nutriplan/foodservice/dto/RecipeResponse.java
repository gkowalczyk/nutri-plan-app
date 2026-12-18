package pl.nutriplan.foodservice.dto;

import java.util.List;
import java.util.UUID;

public record RecipeResponse(
        UUID id,
        String name,
        String instructions,
        Integer servings,
        List<RecipeIngredientResponse> ingredients
) {
}
