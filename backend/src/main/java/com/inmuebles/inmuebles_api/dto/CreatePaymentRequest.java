package com.inmuebles.inmuebles_api.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreatePaymentRequest(@NotNull UUID contractId, @NotNull LocalDate periodStart,
        @NotBlank @Size(max=160) String concept, @NotNull @DecimalMin(value="0.01") BigDecimal amountDue,
        @NotNull LocalDate dueDate) { }
