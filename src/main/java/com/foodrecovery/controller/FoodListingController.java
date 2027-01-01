package com.foodrecovery.controller;

import com.foodrecovery.model.FoodListing;
import com.foodrecovery.repository.FoodListingRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class FoodListingController {

    private final FoodListingRepository repository;

    public FoodListingController(
            FoodListingRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<FoodListing> getAllListings() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<FoodListing> getListing(
            @PathVariable Long id) {

        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<FoodListing> createListing(
            @Valid @RequestBody CreateListingRequest request) {

        FoodListing listing = new FoodListing();

        listing.setFoodName(request.foodName());
        listing.setDescription(request.description());
        listing.setBusinessName(request.businessName());
        listing.setServings(request.servings());
        listing.setAllergens(request.allergens());
        listing.setPickupDeadline(request.pickupDeadline());

        FoodListing saved = repository.save(listing);

        return ResponseEntity.status(201).body(saved);
    }

    public record CreateListingRequest(
            @NotBlank String foodName,
            String description,
            @NotBlank String businessName,
            @Positive int servings,
            String allergens,
            @NotNull @Future OffsetDateTime pickupDeadline
    ) {}
}