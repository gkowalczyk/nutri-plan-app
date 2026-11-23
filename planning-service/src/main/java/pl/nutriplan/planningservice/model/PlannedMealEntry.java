package pl.nutriplan.planningservice.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "planned_meal_entries")
@Getter
@NoArgsConstructor
@Setter
public class PlannedMealEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, length = 255)
    private String userId;

    @Column(name = "planned_on", nullable = false)
    private LocalDate plannedOn;

    @Enumerated(EnumType.STRING)
    @Column(name = "meal_type", nullable = false, length = 20)
    private MealType mealType;

    @Column(name = "food_product_id", nullable = false)
    private UUID foodProductId;

    @Column(name = "food_product_name", nullable = false, length = 150)
    private String foodProductName;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal grams;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal calories;

    @Column(name = "protein_grams", nullable = false, precision = 10, scale = 2)
    private BigDecimal proteinGrams;

    @Column(name = "fat_grams", nullable = false, precision = 10, scale = 2)
    private BigDecimal fatGrams;

    @Column(name = "carbs_grams", nullable = false, precision = 10, scale = 2)
    private BigDecimal carbsGrams;

    public PlannedMealEntry(String userId, LocalDate plannedOn, MealType mealType, UUID foodProductId, String foodProductName, BigDecimal grams, BigDecimal calories, BigDecimal proteinGrams, BigDecimal fatGrams, BigDecimal carbsGrams) {
        this.userId = userId;
        this.plannedOn = plannedOn;
        this.mealType = mealType;
        this.foodProductId = foodProductId;
        this.foodProductName = foodProductName;
        this.grams = grams;
        this.calories = calories;
        this.proteinGrams = proteinGrams;
        this.fatGrams = fatGrams;
        this.carbsGrams = carbsGrams;
    }
}
