package com.foodrecovery.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "food_listings")
public class FoodListing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String foodName;

    private String description;

    @Column(nullable = false)
    private String businessName;

    @Column(nullable = false)
    private int servings;

    private String allergens;

    @Column(nullable = false)
    private OffsetDateTime pickupDeadline;

    @Column(nullable = false)
    private String status = "AVAILABLE";

    public FoodListing() {

    }

    public Long getId() {
        return id;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public int getServings() {
        return servings;
    }

    public void setServings(int servings) {
        this.servings = servings;
    }

    public String getAllergens() {
        return allergens;
    }

    public void setAllergens(String allergens) {
        this.allergens = allergens;
    }

    public OffsetDateTime getPickupDeadline() {
        return pickupDeadline;
    }

    public void setPickupDeadline(OffsetDateTime pickupDeadline) {
        this.pickupDeadline = pickupDeadline;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
