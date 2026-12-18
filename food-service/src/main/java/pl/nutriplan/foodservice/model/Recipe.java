package pl.nutriplan.foodservice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "recipes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String instructions;

    @Column(nullable = false)
    private Integer servings;

    @OneToMany(
            mappedBy = "recipe",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<RecipeIngredient> ingredientList = new ArrayList<>();

    public Recipe(String name, String instructions, Integer servings) {
        this.name = name;
        this.instructions = instructions;
        this.servings = servings;
    }

    public void addIngredient(FoodProduct foodProduct,
                              BigDecimal grams) {
        ingredientList.add(new RecipeIngredient(this, foodProduct, grams));
    }

    public void updateDetails(String name, String instructions, Integer servings) {
        this.name = name;
        this.instructions = instructions;
        this.servings = servings;
    }
}
