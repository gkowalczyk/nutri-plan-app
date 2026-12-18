package pl.nutriplan.foodservice.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record RecipeIngredientResponse(
        UUID foodProductId,
        String foodProductName,
        BigDecimal grams
) {
}
