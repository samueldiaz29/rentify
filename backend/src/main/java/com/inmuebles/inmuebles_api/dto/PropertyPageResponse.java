package com.inmuebles.inmuebles_api.dto;

import java.util.List;

public record PropertyPageResponse(
        List<PropertyResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        long availableCount,
        long occupiedCount
) {
}
