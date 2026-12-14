package com.inmuebles.inmuebles_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record RegisterPaymentChargeRequest(@NotNull LocalDate paidAt, @NotBlank @Size(max=40) String paymentMethod) { }
