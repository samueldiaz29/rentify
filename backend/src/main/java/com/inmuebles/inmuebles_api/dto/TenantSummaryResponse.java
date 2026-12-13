package com.inmuebles.inmuebles_api.dto;

import java.time.LocalDate;
import java.util.UUID;

public record TenantSummaryResponse(
        UUID id,
        String fullName,
        String email,
        String phone,
        TenantStatus status,
        String currentPropertyName,
        LocalDate contractStartDate
) { }
