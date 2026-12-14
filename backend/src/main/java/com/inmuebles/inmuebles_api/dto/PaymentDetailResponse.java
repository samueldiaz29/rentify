package com.inmuebles.inmuebles_api.dto;

import com.inmuebles.inmuebles_api.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record PaymentDetailResponse(UUID id, UUID contractId, String contractReference, String concept,
        UUID propertyId, String propertyName, String propertyAddress, UUID tenantId, String tenantName,
        LocalDate periodStart, BigDecimal amountDue, LocalDate dueDate, PaymentStatus status,
        LocalDate paidAt, String paymentMethod, LocalDateTime createdAt, LocalDateTime updatedAt,
        LocalDateTime reversedAt, String reversalReason) { }
