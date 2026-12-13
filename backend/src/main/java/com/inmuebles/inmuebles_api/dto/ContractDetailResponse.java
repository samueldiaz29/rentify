package com.inmuebles.inmuebles_api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ContractDetailResponse(
        UUID id,
        String reference,
        UUID propertyId,
        String propertyName,
        String propertyAddress,
        UUID tenantId,
        String tenantName,
        String tenantEmail,
        String tenantPhone,
        LocalDate startDate,
        LocalDate endDate,
        ContractStatus status,
        ContractEffectiveStatus effectiveStatus,
        BigDecimal monthlyRent,
        BigDecimal depositAmount,
        Integer paymentDay
) { }
