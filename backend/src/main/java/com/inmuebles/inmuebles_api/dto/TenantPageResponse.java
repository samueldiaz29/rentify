package com.inmuebles.inmuebles_api.dto;

import java.util.List;

public record TenantPageResponse(
        List<TenantSummaryResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        long tenantCount,
        long activeCount,
        long withoutContractCount,
        long expiringContractsCount
) { }
