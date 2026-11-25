package pl.nutriplan.planningservice.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record PantryItemRequest(
       @NotNull
       @PositiveOrZero
       @Digits(integer = 6, fraction = 2)
       BigDecimal grams
) {
}
