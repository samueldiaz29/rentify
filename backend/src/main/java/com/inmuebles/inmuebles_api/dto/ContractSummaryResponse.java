package com.inmuebles.inmuebles_api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ContractSummaryResponse(
        UUID id,
        String reference,
        UUID propertyId,
        String propertyName,
        UUID tenantId,
        String tenantName,
        LocalDate startDate,
        LocalDate endDate,
        ContractStatus status,
        ContractEffectiveStatus effectiveStatus,
        BigDecimal monthlyRent
) { }
