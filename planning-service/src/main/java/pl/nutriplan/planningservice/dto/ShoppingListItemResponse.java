package pl.nutriplan.planningservice.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ShoppingListItemResponse(
        UUID foodProductId,
        String foodProductName,
        BigDecimal grams
) {
}
