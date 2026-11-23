package pl.nutriplan.planningservice.mapper;

import org.springframework.stereotype.Component;
import pl.nutriplan.planningservice.dto.PlannedMealEntryResponse;
import pl.nutriplan.planningservice.model.PlannedMealEntry;

@Component
public class PlannedMealEntryMapper {
    public PlannedMealEntryResponse toPlannedMealEntryResponse(PlannedMealEntry plannedMealEntry) {
        return new PlannedMealEntryResponse(
                plannedMealEntry.getId(),
                plannedMealEntry.getPlannedOn(),
                plannedMealEntry.getMealType(),
                plannedMealEntry.getFoodProductId(),
                plannedMealEntry.getFoodProductName(),
                plannedMealEntry.getGrams(),
                plannedMealEntry.getCalories(),
                plannedMealEntry.getProteinGrams(),
                plannedMealEntry.getFatGrams(),
                plannedMealEntry.getCarbsGrams()
        );
    }
}
