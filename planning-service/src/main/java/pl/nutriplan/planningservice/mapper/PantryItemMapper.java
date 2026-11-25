package pl.nutriplan.planningservice.mapper;

import org.springframework.stereotype.Component;
import pl.nutriplan.planningservice.dto.PantryItemResponse;
import pl.nutriplan.planningservice.model.PantryItem;

@Component
public class PantryItemMapper {

    public PantryItemResponse toPantryItemResponse(PantryItem pantryItem) {
        return new PantryItemResponse(
                pantryItem.getId(),
                pantryItem.getFoodProductId(),
                pantryItem.getFoodProductName(),
                pantryItem.getGrams()
        );
    }
}
