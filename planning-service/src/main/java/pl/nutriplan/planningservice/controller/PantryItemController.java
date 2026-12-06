package pl.nutriplan.planningservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.nutriplan.planningservice.dto.PantryItemRequest;
import pl.nutriplan.planningservice.dto.PantryItemResponse;
import pl.nutriplan.planningservice.service.PantryItemService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/pantry")
@RequiredArgsConstructor
public class PantryItemController {

    private final PantryItemService service;

    @PutMapping("/{foodProductId}")
    public PantryItemResponse setQuantity(
            @PathVariable("foodProductId") UUID foodProductId,
            @Valid @RequestBody PantryItemRequest pantryItemRequest) {
        return service.setQuantity(foodProductId, pantryItemRequest);
    }

    @GetMapping
    public List<PantryItemResponse> getItems() {
        return service.getItems();
    }

    @DeleteMapping("/{foodProductId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(
            @PathVariable("foodProductId") UUID foodProductId
    ) {
        service.deleteItem(foodProductId);
    }
}
