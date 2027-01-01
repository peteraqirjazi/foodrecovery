package com.foodrecovery.dto;

import com.foodrecovery.model.RecipientCategory;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record RecipientProfileRequest(
        @NotBlank @Size(max = 255) String recipientName,
        @NotNull(message = "Choose a recipient category.") RecipientCategory recipientCategory,
        @NotBlank @Size(max = 255) String streetAddress,
        @NotBlank @Size(max = 255) String city,
        @NotBlank @Size(max = 100) String state,
        @NotBlank @Pattern(regexp = ProfileFormats.POSTAL_CODE, message = ProfileFormats.POSTAL_MESSAGE)
        String postalCode,
        @NotBlank @Pattern(regexp = ProfileFormats.PHONE, message = ProfileFormats.PHONE_MESSAGE)
        String phoneNumber,
        @NotNull @DecimalMin("0.01") @DecimalMax("12500")
        @Digits(integer = 5, fraction = 2, message = "Use at most two decimal places.")
        BigDecimal collectionRadiusMiles,
        @NotNull @Positive Integer dailyServingDemand,
        @NotNull @Positive Integer storageCapacityServings,
        Boolean hasRefrigeration,
        Boolean hasFreezer,
        @Size(max = 255) String collectionInstructions
) {
    public RecipientProfileRequest {
        // Browsers omit unchecked boxes from form posts.
        hasRefrigeration = Boolean.TRUE.equals(hasRefrigeration);
        hasFreezer = Boolean.TRUE.equals(hasFreezer);
    }
}
