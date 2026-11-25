package pl.nutriplan.planningservice.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@NoArgsConstructor
@Table(name = "pantry_items",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_pantry_items_user_product",
                columnNames = {"user_id", "food_product_id"}))
@Getter
@Setter
public class PantryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, length = 255)
    private String userId;

    @Column(name = "food_product_id", nullable = false)
    private UUID foodProductId;

    @Column(name = "food_product_name", nullable = false, length = 150)
    private String foodProductName;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal grams;

    public PantryItem(String userId, UUID foodProductId, String foodProductName, BigDecimal grams) {
        this.userId = userId;
        this.foodProductId = foodProductId;
        this.foodProductName = foodProductName;
        this.grams = grams;
    }
}


