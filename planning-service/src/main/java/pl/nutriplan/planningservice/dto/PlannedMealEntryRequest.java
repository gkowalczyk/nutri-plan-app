package pl.nutriplan.planningservice.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import pl.nutriplan.planningservice.model.MealType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PlannedMealEntryRequest(
        @NotNull
        UUID foodProductId,

        @NotNull
        LocalDate plannedOn,

        @NotNull
        MealType mealType,

        @NotNull
        @Positive
        @Digits(integer = 6, fraction = 2)
        BigDecimal grams
) {
}
