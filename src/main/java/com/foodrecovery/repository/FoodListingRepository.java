package com.foodrecovery.repository;

import com.foodrecovery.model.FoodListing;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodListingRepository extends JpaRepository<FoodListing, Long> {
}
