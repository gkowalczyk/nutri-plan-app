package pl.nutriplan.planningservice.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PantryItemResponse(
        UUID id,
        UUID foodProductId,
        String productName,
        BigDecimal grams) {
}
