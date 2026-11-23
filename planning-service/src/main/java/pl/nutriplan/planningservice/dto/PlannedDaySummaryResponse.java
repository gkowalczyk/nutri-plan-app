package pl.nutriplan.planningservice.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PlannedDaySummaryResponse(
        LocalDate plannedOn,
        int entryCount,
        BigDecimal calories,
        BigDecimal proteinGrams,
        BigDecimal fatGrams,
        BigDecimal carbsGrams
) {
}
