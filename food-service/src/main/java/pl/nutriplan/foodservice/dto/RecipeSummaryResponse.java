package pl.nutriplan.foodservice.dto;

import java.util.UUID;

public record RecipeSummaryResponse(
        UUID id,
        String name,
        Integer servings
) {
}
