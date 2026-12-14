package com.inmuebles.inmuebles_api.dto;

import com.inmuebles.inmuebles_api.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ReportResponse(
        String ownerName,
        String period,
        LocalDate asOfDate,
        String currencyCode,
        String currencySymbol,
        IncomeSummary income,
        OccupancySummary occupancy,
        List<ReceivableItem> pendingItems,
        List<ReceivableItem> overdueItems
) {
    public record IncomeSummary(BigDecimal expected, BigDecimal collected,
                                 BigDecimal pendingAmount, long pendingCount,
                                 BigDecimal overdueAmount, long overdueCount) { }
    public record OccupancySummary(long total, long occupied, long available, BigDecimal occupancyPercent) { }
    public record ReceivableItem(UUID paymentId, String concept, String propertyName,
                                 BigDecimal amount, LocalDate dueDate, PaymentStatus status) { }
}
