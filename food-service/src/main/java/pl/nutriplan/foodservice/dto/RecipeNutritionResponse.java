package pl.nutriplan.foodservice.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record RecipeNutritionResponse (
        UUID recipeId,
        Integer servings,

        BigDecimal totalCalories,
        BigDecimal totalProteinGrams,
        BigDecimal totalFatGrams,
        BigDecimal totalCarbsGrams,

        BigDecimal caloriesPerServing,
        BigDecimal proteinGramsPerServing,
        BigDecimal fatGramsPerServing,
        BigDecimal carbsGramsPerServing
){
}
