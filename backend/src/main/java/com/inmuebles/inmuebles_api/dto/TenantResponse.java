package com.inmuebles.inmuebles_api.dto;

import java.time.LocalDate;
import java.util.UUID;

public record TenantResponse(
        UUID id,
        String fullName,
        String email,
        String phone,
        TenantDocumentType documentType,
        String documentNumber,
        TenantContactChannel preferredContactChannel,
        TenantStatus status,
        UUID currentPropertyId,
        String currentPropertyName,
        UUID currentContractId,
        LocalDate contractStartDate,
        LocalDate contractEndDate
) { }
