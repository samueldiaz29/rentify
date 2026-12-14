package com.inmuebles.inmuebles_api.service.impl;

import com.inmuebles.inmuebles_api.dto.ReportResponse;
import com.inmuebles.inmuebles_api.repository.ContractRepository;
import com.inmuebles.inmuebles_api.repository.PaymentRepository;
import com.inmuebles.inmuebles_api.repository.PropertyRepository;
import com.inmuebles.inmuebles_api.security.CurrentUserProvider;
import com.inmuebles.inmuebles_api.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {
    // Current payment and contract amounts have no currency column and are stored as PEN.
    private static final String CURRENCY_CODE = "PEN";
    private static final String CURRENCY_SYMBOL = "S/";
    private static final int RECEIVABLE_PREVIEW_SIZE = 5;

    private final CurrentUserProvider currentUser;
    private final PaymentRepository payments;
    private final PropertyRepository properties;
    private final ContractRepository contracts;

    @Override
    public ReportResponse getReport(YearMonth period, LocalDate asOfDate) {
        UUID ownerId = currentUser.getOwnerId();
        LocalDate start = period.atDay(1);
        LocalDate end = period.atEndOfMonth();
        Object[] totals = firstRow(payments.reportTotals(ownerId, start, end, asOfDate));

        BigDecimal expected = money(totals, 0);
        BigDecimal collected = money(totals, 1);
        BigDecimal pendingAmount = money(totals, 2);
        long pendingCount = number(totals, 3);
        BigDecimal overdueAmount = money(totals, 4);
        long overdueCount = number(totals, 5);

        long totalProperties = properties.countReportableByOwner(ownerId);
        long occupied = Math.min(totalProperties, contracts.countOccupiedPropertiesAt(ownerId, asOfDate));
        long available = Math.max(0, totalProperties - occupied);
        BigDecimal occupancyPercent = percentage(occupied, totalProperties);

        var preview = PageRequest.of(0, RECEIVABLE_PREVIEW_SIZE);
        List<ReportResponse.ReceivableItem> pendingItems = payments.findReportPending(ownerId, start, end, asOfDate, preview)
                .stream().map(ReportServiceImpl::toItem).toList();
        List<ReportResponse.ReceivableItem> overdueItems = payments.findReportOverdue(ownerId, start, end, asOfDate, preview)
                .stream().map(ReportServiceImpl::toItem).toList();

        return new ReportResponse(currentUser.getPrincipal().getFullName(), period.toString(), asOfDate,
                CURRENCY_CODE, CURRENCY_SYMBOL,
                new ReportResponse.IncomeSummary(expected, collected, pendingAmount, pendingCount, overdueAmount, overdueCount),
                new ReportResponse.OccupancySummary(totalProperties, occupied, available, occupancyPercent),
                pendingItems, overdueItems);
    }

    private static ReportResponse.ReceivableItem toItem(PaymentRepository.ReportReceivableView row) {
        return new ReportResponse.ReceivableItem(row.getPaymentId(), row.getConcept(), row.getPropertyName(),
                row.getAmount(), row.getDueDate(), row.getStatus());
    }

    private static Object[] firstRow(List<Object[]> rows) {
        return rows == null || rows.isEmpty() ? new Object[0] : rows.get(0);
    }
    private static BigDecimal money(Object[] row, int index) {
        return row == null || row.length <= index || row[index] == null ? BigDecimal.ZERO : new BigDecimal(row[index].toString());
    }
    private static long number(Object[] row, int index) {
        return row == null || row.length <= index || row[index] == null ? 0 : ((Number) row[index]).longValue();
    }
    private static BigDecimal percentage(long part, long total) {
        if (total == 0) return BigDecimal.ZERO.setScale(2);
        return BigDecimal.valueOf(part).multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }
}
