package com.inmuebles.inmuebles_api.service.impl;

import com.inmuebles.inmuebles_api.dto.DashboardResponse;
import com.inmuebles.inmuebles_api.repository.ContractRepository;
import com.inmuebles.inmuebles_api.repository.PaymentRepository;
import com.inmuebles.inmuebles_api.repository.PropertyRepository;
import com.inmuebles.inmuebles_api.security.CurrentUserProvider;
import com.inmuebles.inmuebles_api.service.DashboardService;
import lombok.RequiredArgsConstructor;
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
public class DashboardServiceImpl implements DashboardService {
    // Monetary fields in the current domain model are PEN; there is no per-contract currency column.
    private static final String CURRENCY_CODE = "PEN";
    private static final String CURRENCY_SYMBOL = "S/";
    private final CurrentUserProvider currentUser;
    private final PropertyRepository properties;
    private final PaymentRepository payments;
    private final ContractRepository contracts;

    @Override
    public DashboardResponse getDashboard(YearMonth period) {
        UUID ownerId = currentUser.getOwnerId();
        LocalDate today = LocalDate.now();
        LocalDate start = period.atDay(1);
        LocalDate end = period.atEndOfMonth();
        LocalDate rangeStart = period.minusMonths(5).atDay(1);
        LocalDate rangeEnd = period.atEndOfMonth();

        Object[] propertyCounts = firstRow(properties.dashboardCounts(ownerId));
        long total = number(propertyCounts, 0);
        long available = number(propertyCounts, 1);
        long occupied = Math.max(0, total - available);

        Object[] paymentTotals = firstRow(payments.dashboardTotals(ownerId, start, end, today));
        BigDecimal collected = money(paymentTotals, 0);
        BigDecimal expected = money(paymentTotals, 1);
        BigDecimal pending = money(paymentTotals, 2);
        long pendingCount = number(paymentTotals, 3);
        BigDecimal overdue = money(paymentTotals, 4);
        long overdueCount = number(paymentTotals, 5);
        BigDecimal collectedPercent = percent(collected, expected);
        BigDecimal occupancy = percent(BigDecimal.valueOf(occupied), BigDecimal.valueOf(total));

        List<DashboardResponse.MonthlyIncome> monthlyIncome = payments.dashboardMonthlyIncome(ownerId, rangeStart, rangeEnd)
                .stream().map(row -> new DashboardResponse.MonthlyIncome((String) row[0], money(row, 1))).toList();
        List<DashboardResponse.ExpiringContract> expiring = contracts.findDashboardExpiring(ownerId, today, today.plusDays(60))
                .stream().map(row -> new DashboardResponse.ExpiringContract(row.getId(), row.getPropertyName(), row.getTenantName(), row.getEndDate())).toList();

        return new DashboardResponse(currentUser.getPrincipal().getFullName(), period.toString(), CURRENCY_CODE, CURRENCY_SYMBOL,
                new DashboardResponse.PropertySummary(total, occupied, available, occupancy),
                new DashboardResponse.CollectionSummary(collected, expected, collectedPercent, pending, pendingCount, overdue, overdueCount),
                monthlyIncome, expiring);
    }

    private static BigDecimal percent(BigDecimal part, BigDecimal whole) {
        if (whole.signum() == 0) return BigDecimal.ZERO.setScale(2);
        return part.multiply(BigDecimal.valueOf(100)).divide(whole, 2, RoundingMode.HALF_UP);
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
}
