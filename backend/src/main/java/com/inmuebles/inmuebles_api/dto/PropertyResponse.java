package com.inmuebles.inmuebles_api.dto;

import java.util.UUID;

public record PropertyResponse(
        UUID id,
        String name,
        UUID typeId,
        String type,
        String addressLine,
        String postalCode,
        String city,
        String region,
        Double areaM2,
        Integer bedrooms,
        Integer bathrooms,
        PropertyStatus status,
        String currentTenant
) {
}
