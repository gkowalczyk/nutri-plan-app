package pl.nutriplan.foodservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.nutriplan.foodservice.dto.*;
import pl.nutriplan.foodservice.service.RecipeService;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecipeResponse createRecipe(
            @Valid @RequestBody RecipeRequest request
    ) {
        return recipeService.createRecipe(request);
    }

    @GetMapping("/{recipeId}")
    public RecipeResponse getRecipe(
            @PathVariable("recipeId") UUID recipeId
    ) {
        return recipeService.getRecipe(recipeId);
    }

    @GetMapping
    public List<RecipeSummaryResponse> getRecipes() {
        return recipeService.getRecipeSummary();
    }

    @GetMapping("/{recipeId}/nutrition")
    public RecipeNutritionResponse getNutrition(
            @PathVariable("recipeId") UUID recipeId
    ) {
        return recipeService.getNutrition(recipeId);
    }

    @PutMapping("/recipeId")
    public RecipeResponse updateRecipe(
            @PathVariable("recipeId") UUID recipeId,
            @Valid @RequestBody RecipeRequest request
    ) {
        return recipeService.updateRecipe(recipeId, request);
    }

    @GetMapping("/{recipeId}/portion")
    public RecipePortionResponse calculatePortion(
            @PathVariable("recipeId") UUID recipeId,
            @RequestParam("portions") BigDecimal portions
    ) {
        return recipeService.calculatePortion(recipeId, portions);
    }
}