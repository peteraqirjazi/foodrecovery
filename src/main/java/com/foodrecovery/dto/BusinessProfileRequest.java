package com.foodrecovery.dto;

import com.foodrecovery.model.BusinessCategory;
import jakarta.validation.constraints.*;

public record BusinessProfileRequest(
        @NotBlank @Size(max = 255) String businessName,
        @NotNull(message = "Choose a business category.") BusinessCategory businessCategory,
        @NotBlank @Size(max = 255) String streetAddress,
        @NotBlank @Size(max = 255) String city,
        @NotBlank @Size(max = 100) String state,
        @NotBlank @Pattern(regexp = ProfileFormats.POSTAL_CODE, message = ProfileFormats.POSTAL_MESSAGE)
        String postalCode,
        @NotBlank @Pattern(regexp = ProfileFormats.PHONE, message = ProfileFormats.PHONE_MESSAGE)
        String phoneNumber,
        @Size(max = 255) String pickupInstructions
) {}
