package pl.nutriplan.planningservice.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pl.nutriplan.planningservice.client.FoodPortionResponse;
import pl.nutriplan.planningservice.client.FoodServiceClient;
import pl.nutriplan.planningservice.dto.PlannedDaySummaryResponse;
import pl.nutriplan.planningservice.dto.PlannedMealEntryRequest;
import pl.nutriplan.planningservice.dto.PlannedMealEntryResponse;
import pl.nutriplan.planningservice.mapper.PlannedMealEntryMapper;
import pl.nutriplan.planningservice.model.MealType;
import pl.nutriplan.planningservice.model.PlannedMealEntry;
import pl.nutriplan.planningservice.repository.PlannedMealEntryRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PlannedMealEntryService {

    private static final String DEMO_USER_ID = "demo-user";
    private final FoodServiceClient foodServiceClient;
    private final PlannedMealEntryRepository repository;
    private final PlannedMealEntryMapper mapper;

    @Transactional
    public PlannedMealEntryResponse createEntry(PlannedMealEntryRequest plannedMealEntryRequest) {

        FoodPortionResponse foodPortionResponse = foodServiceClient.calculatePortion(
                plannedMealEntryRequest.foodProductId(),
                plannedMealEntryRequest.grams());

        PlannedMealEntry plannedMealEntry = new PlannedMealEntry(
                DEMO_USER_ID,
                plannedMealEntryRequest.plannedOn(),
                plannedMealEntryRequest.mealType(),
                foodPortionResponse.productId(),
                foodPortionResponse.name(),
                foodPortionResponse.grams(),
                foodPortionResponse.calories(),
                foodPortionResponse.proteinGrams(),
                foodPortionResponse.fatGrams(),
                foodPortionResponse.carbsGrams()
        );

        PlannedMealEntry savedEntry = repository.save(plannedMealEntry);
        return mapper.toPlannedMealEntryResponse(savedEntry);
    }

    public List<PlannedMealEntryResponse> listAll(LocalDate plannedOn) {
        return repository
                .findByUserIdAndPlannedOnOrderByIdAsc(DEMO_USER_ID,
                        plannedOn)
                .stream()
                .map(mapper::toPlannedMealEntryResponse)
                .toList();
    }

    public PlannedDaySummaryResponse getSummary(LocalDate plannedOn) {
        List<PlannedMealEntry> mealEntries = repository
                .findByUserIdAndPlannedOnOrderByIdAsc(DEMO_USER_ID, plannedOn);

        BigDecimal calories = mealEntries
                .stream()
                .map(PlannedMealEntry::getCalories)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal protein = mealEntries.stream()
                .map(PlannedMealEntry::getProteinGrams)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal fat = mealEntries.stream()
                .map(PlannedMealEntry::getFatGrams)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal carbs = mealEntries.stream()
                .map(PlannedMealEntry::getCarbsGrams)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new PlannedDaySummaryResponse(
                plannedOn,
                mealEntries.size(),
                calories,
                protein,
                fat,
                carbs
        );
    }

    @Transactional
    public void deleteEntry(UUID entryId) {

        PlannedMealEntry plannedMealEntry = repository
                .findByIdAndUserId(entryId, DEMO_USER_ID)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Planned meal entity not found"
                ));
        repository.delete(plannedMealEntry);
    }

    @Transactional
    public PlannedMealEntryResponse updateEntry(UUID entryId, PlannedMealEntryRequest plannedMealEntryRequest) {

        FoodPortionResponse foodPortionResponse = foodServiceClient.calculatePortion(
                plannedMealEntryRequest.foodProductId(),
                plannedMealEntryRequest.grams()
        );

        PlannedMealEntry plannedMealEntry = repository
                .findByIdAndUserId(entryId, DEMO_USER_ID)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Planned meal entity not found"
                ));

        plannedMealEntry.setPlannedOn(plannedMealEntryRequest.plannedOn());
        plannedMealEntry.setMealType(plannedMealEntryRequest.mealType());
        plannedMealEntry.setFoodProductId(foodPortionResponse.productId());
        plannedMealEntry.setFoodProductName(foodPortionResponse.name());
        plannedMealEntry.setGrams(foodPortionResponse.grams());
        plannedMealEntry.setCalories(foodPortionResponse.calories());
        plannedMealEntry.setProteinGrams(foodPortionResponse.proteinGrams());
        plannedMealEntry.setCarbsGrams(foodPortionResponse.carbsGrams());
        plannedMealEntry.setFatGrams(foodPortionResponse.fatGrams());

        return mapper.toPlannedMealEntryResponse(plannedMealEntry);
    }
}



