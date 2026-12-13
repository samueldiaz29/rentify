package com.inmuebles.inmuebles_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PropertyTypeRequest(
        @NotBlank @Size(max = 100) String description
) {
}
