package com.inmuebles.inmuebles_api.dto;

import com.inmuebles.inmuebles_api.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PaymentSummaryResponse(UUID id, UUID contractId, String contractReference, String concept,
        UUID propertyId, String propertyName, UUID tenantId, String tenantName, LocalDate periodStart,
        BigDecimal amountDue, LocalDate dueDate, PaymentStatus status, LocalDate paidAt, String paymentMethod) { }
