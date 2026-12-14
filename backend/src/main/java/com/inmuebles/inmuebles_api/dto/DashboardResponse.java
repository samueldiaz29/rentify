package com.inmuebles.inmuebles_api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record DashboardResponse(
        String ownerName,
        String period,
        String currencyCode,
        String currencySymbol,
        PropertySummary properties,
        CollectionSummary collection,
        List<MonthlyIncome> monthlyIncome,
        List<ExpiringContract> expiringContracts
) {
    public record PropertySummary(long total, long occupied, long available, BigDecimal occupancyPercent) { }
    public record CollectionSummary(BigDecimal collected, BigDecimal expected, BigDecimal collectedPercent,
                                   BigDecimal pendingAmount, long pendingCount,
                                   BigDecimal overdueAmount, long overdueCount) { }
    public record MonthlyIncome(String period, BigDecimal amount) { }
    public record ExpiringContract(UUID id, String propertyName, String tenantName, LocalDate endDate) { }
}
