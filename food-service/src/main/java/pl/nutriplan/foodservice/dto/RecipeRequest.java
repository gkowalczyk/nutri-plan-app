package pl.nutriplan.foodservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record RecipeRequest(
        @NotBlank
        @Size(max = 150)
        String name,

        @NotBlank
        String instructions,

        @NotNull
        @Positive
        Integer servings,

        @NotEmpty
        List<@NotNull @Valid RecipeIngredientRequest> ingredientList
) {
}
