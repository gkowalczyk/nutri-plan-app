package pl.nutriplan.planningservice.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pl.nutriplan.planningservice.client.FoodPortionResponse;
import pl.nutriplan.planningservice.client.FoodServiceClient;
import pl.nutriplan.planningservice.dto.PantryItemRequest;
import pl.nutriplan.planningservice.dto.PantryItemResponse;
import pl.nutriplan.planningservice.mapper.PantryItemMapper;
import pl.nutriplan.planningservice.model.PantryItem;
import pl.nutriplan.planningservice.repository.PantryItemRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PantryItemService {

    private final PantryItemRepository pantryItemRepository;
    private static final String DEMO_USER_ID = "demo-user";
    private final FoodServiceClient foodServiceClient;
    private final PantryItemMapper pantryItemMapper;

    @Transactional
    public PantryItemResponse setQuantity(UUID foodProductId, PantryItemRequest pantryItemRequest) {

        PantryItem item = pantryItemRepository.findByUserIdAndFoodProductId(
                        DEMO_USER_ID, foodProductId)
                .orElseGet(() -> {
                    FoodPortionResponse foodPortionResponse = foodServiceClient.calculatePortion(
                            foodProductId, new BigDecimal("100"));
                    return new PantryItem(
                            DEMO_USER_ID,
                            foodPortionResponse.productId(),
                            foodPortionResponse.name(),
                            pantryItemRequest.grams()
                    );
                });
        item.setGrams(pantryItemRequest.grams());
        PantryItem savedItem = pantryItemRepository.save(item);
        return pantryItemMapper.toPantryItemResponse(savedItem);

    }

    public List<PantryItemResponse> getItems() {
        return pantryItemRepository
                .findByUserIdOrderByFoodProductNameAsc(DEMO_USER_ID)
                .stream()
                .map(pantryItemMapper::toPantryItemResponse)
                .toList();
    }

    @Transactional
    public void deleteItem(UUID foodProductID) {
        PantryItem pantryItem = pantryItemRepository
                .findByUserIdAndFoodProductId(DEMO_USER_ID,
                        foodProductID).orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pantry item not found"
                ));
        pantryItemRepository.delete(pantryItem);
    }
}
