package com.inmuebles.inmuebles_api.controller;

import com.inmuebles.inmuebles_api.dto.TenantCreateRequest;
import com.inmuebles.inmuebles_api.dto.TenantDetailResponse;
import com.inmuebles.inmuebles_api.dto.TenantPageResponse;
import com.inmuebles.inmuebles_api.dto.TenantOptionsPageResponse;
import com.inmuebles.inmuebles_api.dto.TenantResponse;
import com.inmuebles.inmuebles_api.dto.TenantStatus;
import com.inmuebles.inmuebles_api.dto.TenantUpdateRequest;
import com.inmuebles.inmuebles_api.service.TenantService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor
@Validated
public class TenantController {
    private final TenantService tenantService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TenantResponse create(@Valid @RequestBody TenantCreateRequest request) {
        return tenantService.create(request);
    }

    @PutMapping("/{id}")
    public TenantResponse update(@PathVariable UUID id, @Valid @RequestBody TenantUpdateRequest request) {
        return tenantService.update(id, request);
    }

    @GetMapping("/{id}")
    public TenantDetailResponse get(@PathVariable UUID id) { return tenantService.get(id); }

    @GetMapping("/options")
    public TenantOptionsPageResponse options(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "100") @Min(1) @Max(100) int size
    ) { return tenantService.options(page, size); }

    @GetMapping
    public TenantPageResponse list(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) TenantStatus status
    ) {
        return tenantService.list(page, size, search, status);
    }
}
