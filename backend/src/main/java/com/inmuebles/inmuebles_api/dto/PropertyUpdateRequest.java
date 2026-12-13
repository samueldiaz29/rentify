package com.inmuebles.inmuebles_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record PropertyUpdateRequest(
        @NotBlank String name,
        @NotNull UUID typeId,
        @NotBlank String addressLine,
        String postalCode,
        String city,
        String region,
        @Positive Double areaM2,
        @Positive Integer bedrooms,
        @Positive Integer bathrooms,
        @NotNull PropertyStatus status
) {
}
