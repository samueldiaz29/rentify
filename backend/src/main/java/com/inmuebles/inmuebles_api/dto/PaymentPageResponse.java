package com.inmuebles.inmuebles_api.dto;

import java.math.BigDecimal;
import java.util.List;

public record PaymentPageResponse(List<PaymentSummaryResponse> content, int page, int size,
        long totalElements, int totalPages, BigDecimal collectedAmount, long collectedCount,
        BigDecimal pendingAmount, long pendingCount, BigDecimal overdueAmount, long overdueCount) { }
