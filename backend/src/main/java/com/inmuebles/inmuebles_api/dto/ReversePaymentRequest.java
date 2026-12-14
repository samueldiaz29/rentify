package com.inmuebles.inmuebles_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReversePaymentRequest(@NotBlank @Size(max=500) String reason) { }
