package pl.nutriplan.foodservice.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record RecipeIngredientRequest(

        @NotNull
        UUID foodProductId,

        @NotNull
        @Positive
        @Digits(integer = 6, fraction = 2)
        BigDecimal grams
) {
}
