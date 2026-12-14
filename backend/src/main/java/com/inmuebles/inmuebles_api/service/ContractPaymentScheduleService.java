package com.inmuebles.inmuebles_api.service;

import com.inmuebles.inmuebles_api.dto.ContractStatus;
import com.inmuebles.inmuebles_api.enums.PaymentStatus;
import com.inmuebles.inmuebles_api.model.Contract;
import com.inmuebles.inmuebles_api.model.Payment;
import com.inmuebles.inmuebles_api.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ContractPaymentScheduleService {
    private static final Locale SPANISH = Locale.forLanguageTag("es-PE");
    private final PaymentRepository paymentRepository;

    @Transactional(propagation = Propagation.MANDATORY)
    public void generateMissingPayments(Contract contract) {
        if (contract.getStatus() != ContractStatus.ACTIVE || !Boolean.TRUE.equals(contract.getEnabled())) return;

        Set<LocalDate> existingPeriods = new HashSet<>(paymentRepository.findPeriodStartsByContractAndOwner(
                contract.getId(), contract.getOwner().getId()));
        int paymentDay = contract.getPaymentDay() == null
                ? contract.getStartDate().getDayOfMonth()
                : contract.getPaymentDay();

        YearMonth month = YearMonth.from(contract.getStartDate());
        YearMonth lastMonth = YearMonth.from(contract.getEndDate());
        List<Payment> schedule = new ArrayList<>();
        while (!month.isAfter(lastMonth)) {
            LocalDate periodStart = month.atDay(1);
            if (!existingPeriods.contains(periodStart)) {
                LocalDate dueDate = month.atDay(Math.min(paymentDay, month.lengthOfMonth()));
                if (month.equals(YearMonth.from(contract.getStartDate())) && dueDate.isBefore(contract.getStartDate())) {
                    dueDate = contract.getStartDate();
                }
                String monthLabel = month.getMonth().getDisplayName(TextStyle.FULL, SPANISH);
                String concept = "Renta mensual - " + monthLabel + " de " + month.getYear();
                schedule.add(Payment.builder()
                        .owner(contract.getOwner())
                        .contract(contract)
                        .periodStart(periodStart)
                        .concept(concept)
                        .amountDue(contract.getMonthlyRent())
                        .dueDate(dueDate)
                        .status(PaymentStatus.PENDIENTE)
                        .enabled(true)
                        .build());
            }
            month = month.plusMonths(1);
        }
        if (!schedule.isEmpty()) paymentRepository.saveAll(schedule);
    }
}
