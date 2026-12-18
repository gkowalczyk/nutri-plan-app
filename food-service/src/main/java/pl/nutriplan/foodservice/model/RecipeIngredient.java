package pl.nutriplan.foodservice.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Table(
        name = "recipe_ingredients",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_recipe_ingredients_recipe_product",
                columnNames = {"recipe_id", "food_product_id"}
        )
)
public class RecipeIngredient {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipe_id", nullable = false)

    private Recipe recipe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "food_product_id", nullable = false)
    private FoodProduct foodProduct;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal grams;

    public RecipeIngredient(Recipe recipe, FoodProduct foodProduct, BigDecimal grams) {
        this.recipe = recipe;
        this.foodProduct = foodProduct;
        this.grams = grams;
    }
    public void updateGrams(BigDecimal grams) {
        this.grams = grams;
    }
}
