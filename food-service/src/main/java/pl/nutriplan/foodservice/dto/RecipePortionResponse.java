package pl.nutriplan.foodservice.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Represents a recipe scaled to the requested number of servings.
 *
 * <p>Nutritional values and ingredient quantities refer to all requested
 * servings combined.
 *
 * @param recipeId     identifier of the source recipe
 * @param name         recipe name
 * @param portions     requested number of servings; fractional values are supported
 * @param calories     total energy in kilocalories (kcal)
 * @param proteinGrams total protein in grams
 * @param fatGrams     total fat in grams
 * @param carbsGrams   total carbohydrates in grams
 * @param ingredients  ingredients with quantities scaled to the requested servings
 */
public record RecipePortionResponse(
        UUID recipeId,
        String name,
        BigDecimal portions,
        BigDecimal calories,
        BigDecimal proteinGrams,
        BigDecimal fatGrams,
        BigDecimal carbsGrams,
        List<RecipeIngredientResponse> ingredients
) {
}
