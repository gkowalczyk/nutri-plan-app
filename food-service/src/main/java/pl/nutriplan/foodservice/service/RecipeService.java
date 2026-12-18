package pl.nutriplan.foodservice.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pl.nutriplan.foodservice.dto.*;
import pl.nutriplan.foodservice.mapper.RecipeMapper;
import pl.nutriplan.foodservice.model.FoodProduct;
import pl.nutriplan.foodservice.model.Recipe;
import pl.nutriplan.foodservice.model.RecipeIngredient;
import pl.nutriplan.foodservice.repository.FoodProductRepository;
import pl.nutriplan.foodservice.repository.RecipeRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecipeService {


    private final RecipeRepository recipeRepository;
    private final FoodProductRepository foodProductRepository;
    private final RecipeMapper recipeMapper;

    @Transactional
    public RecipeResponse createRecipe(RecipeRequest recipeRequest) {

        Recipe recipe = new Recipe(
                recipeRequest.name(),
                recipeRequest.instructions(),
                recipeRequest.servings()
        );

        validateUniqueProducts(recipeRequest);

        recipeRequest.ingredientList()
                .forEach(ingredient -> {
                    FoodProduct foodProduct = foodProductRepository
                            .findById(ingredient.foodProductId())
                            .orElseThrow(() -> new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Food product not found: "
                                            + ingredient.foodProductId()
                            ));
                    recipe.addIngredient(foodProduct, ingredient.grams());
                });
        Recipe savedRecipe = recipeRepository.save(recipe);
        return recipeMapper.toRecipeResponse(savedRecipe);
    }

    private void validateUniqueProducts(RecipeRequest recipeRequest) {

        Set<UUID> productIdSet = new HashSet<>();
        recipeRequest.ingredientList().forEach(ingredient -> {
            if (!productIdSet.add(ingredient.foodProductId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Product already exists");
            }
        });
    }

    @Transactional
    public RecipeResponse getRecipe(UUID id) {
        return recipeMapper.toRecipeResponse(recipeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found" + id)));
    }

    public List<RecipeSummaryResponse> getRecipeSummary() {
        return recipeRepository.findAllByOrderByNameAscIdAsc()
                .stream()
                .map(recipeMapper::toRecipeSummaryResponse)
                .toList();
    }

    private BigDecimal sumNutrient(Recipe recipe,
                                   Function<FoodProduct, BigDecimal> ingredients) {
        return recipe.getIngredientList()
                .stream()
                .map(ingredient -> {
                    BigDecimal valuePer100g = ingredients.apply(ingredient.getFoodProduct());
                    BigDecimal factor = ingredient.getGrams().movePointLeft(2);
                    return valuePer100g.multiply(factor);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional
    public RecipeNutritionResponse getNutrition(UUID recipeId) {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Recipe not found" + recipeId));
        BigDecimal calories = sumNutrient(recipe, FoodProduct::getCaloriesPer100g);
        BigDecimal protein = sumNutrient(recipe, FoodProduct::getProteinPer100g);
        BigDecimal fat = sumNutrient(recipe, FoodProduct::getFatPer100g);
        BigDecimal carbs = sumNutrient(recipe, FoodProduct::getCarbsPer100g);

        BigDecimal servings = BigDecimal.valueOf(recipe.getServings());

        return new RecipeNutritionResponse(
                recipe.getId(),
                recipe.getServings(),
                calories.setScale(2, RoundingMode.HALF_UP),
                protein.setScale(2, RoundingMode.HALF_UP),
                fat.setScale(2, RoundingMode.HALF_UP),
                carbs.setScale(2, RoundingMode.HALF_UP),
                calories.divide(servings, 2, RoundingMode.HALF_UP),
                protein.divide(servings, 2, RoundingMode.HALF_UP),
                fat.divide(servings, 2, RoundingMode.HALF_UP),
                carbs.divide(servings, 2, RoundingMode.HALF_UP)
        );
    }

    @Transactional
    public RecipeResponse updateRecipe(UUID recipeId, RecipeRequest recipeRequest) {

        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Recipe not found: " + recipeId
                ));
        validateUniqueProducts(recipeRequest);

        Set<UUID> productIdSet = recipeRequest.ingredientList()
                .stream()
                .map(RecipeIngredientRequest::foodProductId)
                .collect(Collectors.toSet());

        recipe.getIngredientList().removeIf(
                ingredient -> !productIdSet.contains(
                        ingredient.getFoodProduct().getId()));


        recipeRequest.ingredientList().forEach(ingredientRequest -> {

            RecipeIngredient existingIngredient = recipe.getIngredientList()
                    .stream()
                    .filter(ingredient -> ingredient.getFoodProduct().getId()
                            .equals(ingredientRequest.foodProductId()))
                    .findFirst()
                    .orElse(null);
            if (existingIngredient != null) {
                existingIngredient.updateGrams(ingredientRequest.grams());
            } else {
                FoodProduct foodProduct = foodProductRepository
                        .findById(ingredientRequest.foodProductId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Food product not found" + ingredientRequest.foodProductId()));

                recipe.addIngredient(foodProduct, ingredientRequest.grams());
            }
        });
        recipe.updateDetails(recipeRequest.name(),
                recipeRequest.instructions(),
                recipeRequest.servings());
        return recipeMapper.toRecipeResponse(recipe);
    }

    @Transactional
    public RecipePortionResponse calculatePortion(
            UUID recipeId,
            BigDecimal portions
    ) {

        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Recipe not found" + recipeId));

        BigDecimal recipeServings = BigDecimal.valueOf(recipe.getServings());

           List<RecipeIngredientResponse> recipeIngredientResponseList = recipe.getIngredientList()
                .stream()
                .map(ingredient -> new RecipeIngredientResponse(
                        ingredient.getFoodProduct().getId(),
                        ingredient.getFoodProduct().getName(),
                        ingredient.getGrams()
                                .multiply(portions)
                                .divide(recipeServings, 2, RoundingMode.HALF_UP)
                )).toList();

        return new  RecipePortionResponse(
                recipe.getId(),
                recipe.getName(),
                portions,
                sumNutrient(recipe, FoodProduct::getCaloriesPer100g)
                        .multiply(portions)
                        .divide(recipeServings, 2, RoundingMode.HALF_UP),

                sumNutrient(recipe, FoodProduct::getProteinPer100g)
                        .multiply(portions)
                        .divide(recipeServings, 2, RoundingMode.HALF_UP),

                sumNutrient(recipe, FoodProduct::getFatPer100g)
                        .multiply(portions)
                        .divide(recipeServings, 2, RoundingMode.HALF_UP),

                sumNutrient(recipe, FoodProduct::getCarbsPer100g)
                        .multiply(portions)
                        .divide(recipeServings, 2, RoundingMode.HALF_UP),
                recipeIngredientResponseList
        );
    }
}


