package com.inmuebles.inmuebles_api.controller;

import com.inmuebles.inmuebles_api.dto.PropertyTypeRequest;
import com.inmuebles.inmuebles_api.dto.PropertyTypeResponse;
import com.inmuebles.inmuebles_api.service.PropertyTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/property-types")
@RequiredArgsConstructor
public class PropertyTypeController {
    private final PropertyTypeService service;

    @GetMapping
    public List<PropertyTypeResponse> list() { return service.list(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PropertyTypeResponse create(@Valid @RequestBody PropertyTypeRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public PropertyTypeResponse update(@PathVariable UUID id, @Valid @RequestBody PropertyTypeRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) { service.delete(id); }
}
