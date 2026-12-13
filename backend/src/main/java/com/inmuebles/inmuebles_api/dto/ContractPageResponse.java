package com.inmuebles.inmuebles_api.dto;

import java.math.BigDecimal;
import java.util.List;

public record ContractPageResponse(
        List<ContractSummaryResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        long activeCount,
        long expiringCount,
        BigDecimal activeMonthlyRent
) { }
