package com.inmuebles.inmuebles_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TenantUpdateRequest(
        @NotBlank @Size(max = 160) String fullName,
        @Email @Size(max = 254) String email,
        @Size(max = 32) String phone,
        TenantContactChannel preferredContactChannel,
        TenantDocumentType documentType,
        @Size(max = 30) String documentNumber
) { }
