package com.inmuebles.inmuebles_api.controller;

import com.inmuebles.inmuebles_api.dto.*;
import com.inmuebles.inmuebles_api.service.ContractService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/contracts")
@RequiredArgsConstructor
@Validated
public class ContractController {
    private final ContractService contractService;

    @GetMapping("/options")
    public ContractOptionsResponse options() { return contractService.options(); }

    @GetMapping("/reference")
    public ContractReferenceResponse reference() { return new ContractReferenceResponse(contractService.generateReference()); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContractDetailResponse create(@Valid @RequestBody ContractCreateRequest request) {
        return contractService.create(request);
    }

    @PutMapping("/{id}")
    public ContractDetailResponse update(@PathVariable UUID id, @Valid @RequestBody ContractUpdateRequest request) {
        return contractService.update(id, request);
    }

    @GetMapping("/{id}")
    public ContractDetailResponse get(@PathVariable UUID id) { return contractService.get(id); }

    @GetMapping
    public ContractPageResponse list(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) ContractEffectiveStatus status
    ) { return contractService.list(page, size, search, status); }
}
