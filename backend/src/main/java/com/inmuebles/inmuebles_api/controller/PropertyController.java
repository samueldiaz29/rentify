package com.inmuebles.inmuebles_api.controller;

import com.inmuebles.inmuebles_api.dto.PropertyCreateRequest;
import com.inmuebles.inmuebles_api.dto.PropertyPageResponse;
import com.inmuebles.inmuebles_api.dto.PropertyOptionsResponse;
import com.inmuebles.inmuebles_api.dto.PropertyResponse;
import com.inmuebles.inmuebles_api.dto.PropertyStatus;
import com.inmuebles.inmuebles_api.dto.PropertyUpdateRequest;
import com.inmuebles.inmuebles_api.security.CustomUserDetails;
import com.inmuebles.inmuebles_api.service.PropertyService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/properties")
@RequiredArgsConstructor
@Validated
public class PropertyController {
    private final PropertyService propertyService;

    @GetMapping("/options")
    public PropertyOptionsResponse options() { return propertyService.options(); }

    @PostMapping
    public ResponseEntity<PropertyResponse> create(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody PropertyCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(propertyService.create(user.getId(), request));
    }

    @PutMapping("/{id}")
    public PropertyResponse update(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable UUID id,
            @Valid @RequestBody PropertyUpdateRequest request
    ) {
        return propertyService.update(user.getId(), id, request);
    }

    @GetMapping("/{id}")
    public PropertyResponse get(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable UUID id
    ) {
        return propertyService.get(user.getId(), id);
    }

    @GetMapping
    public PropertyPageResponse list(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) PropertyStatus status
    ) {
        return propertyService.list(user.getId(), page, size, search, status);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable UUID id
    ) {
        propertyService.delete(user.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
