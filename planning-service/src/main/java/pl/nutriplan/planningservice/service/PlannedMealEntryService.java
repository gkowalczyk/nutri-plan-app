package pl.nutriplan.planningservice.service;

import jakarta.persistence.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pl.nutriplan.planningservice.client.FoodPortionResponse;
import pl.nutriplan.planningservice.client.FoodServiceClient;
import pl.nutriplan.planningservice.dto.*;
import pl.nutriplan.planningservice.mapper.PlannedMealEntryMapper;
import pl.nutriplan.planningservice.model.PantryItem;
import pl.nutriplan.planningservice.model.PlannedMealEntry;
import pl.nutriplan.planningservice.repository.PantryItemRepository;
import pl.nutriplan.planningservice.repository.PlannedMealEntryRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlannedMealEntryService {

    private static final String DEMO_USER_ID = "demo-user";
    private final FoodServiceClient foodServiceClient;
    private final PlannedMealEntryRepository repository;
    private final PlannedMealEntryMapper mapper;
    private final PantryItemRepository pantryItemRepository;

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

    public List<PlannedMealEntryResponse> listAllByUserIdAndDate(
            LocalDate from, LocalDate to) {
        return repository.saveAll(repository.findByUserIdAndPlannedOnBetweenOrderByPlannedOnAscIdAsc(
                        DEMO_USER_ID, from, to))
                .stream()
                .map(mapper::toPlannedMealEntryResponse)
                .toList();
    }

    public List<ShoppingListItemResponse> getShoppingListItem(LocalDate from, LocalDate to) {

        List<PlannedMealEntry> plannedMealEntryList =
                repository.findByUserIdAndPlannedOnBetweenOrderByPlannedOnAscIdAsc(DEMO_USER_ID, from, to);

        Map<UUID, List<PlannedMealEntry>> listMap = plannedMealEntryList
                .stream()
                .collect(Collectors.groupingBy(PlannedMealEntry::getFoodProductId));

        Map<UUID, BigDecimal> availableGramsByProduct = pantryItemRepository
                .findByUserIdOrderByFoodProductNameAsc(DEMO_USER_ID)
                .stream()
                .collect(Collectors.toMap(
                        PantryItem::getFoodProductId,
                        PantryItem::getGrams
                ));


        return listMap
                .entrySet()
                .stream()
                .map(group -> {
                    UUID productId = group.getKey();
                    List<PlannedMealEntry> list = group.getValue();

                    BigDecimal grams = list
                            .stream()
                            .map(PlannedMealEntry::getGrams)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    BigDecimal availableGrams = availableGramsByProduct.getOrDefault(productId, BigDecimal.ZERO);

                    BigDecimal gramsToBuy = grams.subtract(availableGrams).max(BigDecimal.ZERO);

                    return new ShoppingListItemResponse(
                            group.getKey(),
                            list.get(0).getFoodProductName(),
                            gramsToBuy
                    );
                }).filter(item -> item.grams().signum() > 0)
                .sorted(Comparator.comparing(ShoppingListItemResponse::foodProductName))
                .collect(Collectors.toList());
    }

    public PlannedMealEntryResponse getPlannedMealEntry(UUID entryId) {
        PlannedMealEntry plannedMealEntry = repository
                .findByIdAndUserId(entryId, DEMO_USER_ID)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Planned meal entity not found"
                ));
        return mapper.toPlannedMealEntryResponse(plannedMealEntry);
    }
}


