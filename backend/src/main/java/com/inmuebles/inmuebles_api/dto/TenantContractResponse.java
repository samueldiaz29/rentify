package com.inmuebles.inmuebles_api.dto;

import java.time.LocalDate;
import java.util.UUID;

public record TenantContractResponse(
        UUID id,
        UUID propertyId,
        String propertyName,
        LocalDate startDate,
        LocalDate endDate,
        boolean active
) { }
