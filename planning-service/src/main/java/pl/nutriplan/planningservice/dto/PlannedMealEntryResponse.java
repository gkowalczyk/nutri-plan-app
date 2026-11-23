package pl.nutriplan.planningservice.dto;

import pl.nutriplan.planningservice.model.MealType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PlannedMealEntryResponse(
        UUID id,
        LocalDate plannedOn,
        MealType mealType,
        UUID foodProductId,
        String foodProductName,
        BigDecimal grams,
        BigDecimal calories,
        BigDecimal proteinGrams,
        BigDecimal fatGrams,
        BigDecimal carbsGrams
) {
}
