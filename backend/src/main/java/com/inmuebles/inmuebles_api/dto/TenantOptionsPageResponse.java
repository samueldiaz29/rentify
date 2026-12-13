package com.inmuebles.inmuebles_api.dto;

import java.util.List;

public record TenantOptionsPageResponse(
        List<TenantOptionResponse> content,
        int page,
        int size,
        int totalPages,
        List<SelectOptionResponse> statuses,
        List<SelectOptionResponse> documentTypes,
        List<SelectOptionResponse> contactChannels
) { }
