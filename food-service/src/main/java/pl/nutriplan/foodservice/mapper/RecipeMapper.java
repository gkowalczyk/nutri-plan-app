package pl.nutriplan.foodservice.mapper;

import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import pl.nutriplan.foodservice.dto.RecipeIngredientResponse;
import pl.nutriplan.foodservice.dto.RecipeResponse;
import pl.nutriplan.foodservice.dto.RecipeSummaryResponse;
import pl.nutriplan.foodservice.model.Recipe;

import java.util.ArrayList;
import java.util.List;

@Component
public class RecipeMapper {

    public RecipeResponse toRecipeResponse(Recipe recipe) {

        List<RecipeIngredientResponse> recipeIngredientResponseList =
                recipe.getIngredientList()
                        .stream()
                        .map(ingredient -> new RecipeIngredientResponse(
                                ingredient.getFoodProduct().getId(),
                                ingredient.getFoodProduct().getName(),
                                ingredient.getGrams()
                        ))
                        .toList();

        return new RecipeResponse(
                recipe.getId(),
                recipe.getName(),
                recipe.getInstructions(),
                recipe.getServings(),
                recipeIngredientResponseList
        );
    }

    public RecipeSummaryResponse toRecipeSummaryResponse(Recipe recipe) {
        return new RecipeSummaryResponse(
                recipe.getId(),
                recipe.getName(),
                recipe.getServings()
        );
    }
}
