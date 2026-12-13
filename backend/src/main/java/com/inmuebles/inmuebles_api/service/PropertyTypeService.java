package com.inmuebles.inmuebles_api.service;

import com.inmuebles.inmuebles_api.dto.PropertyTypeRequest;
import com.inmuebles.inmuebles_api.dto.PropertyTypeResponse;

import java.util.List;
import java.util.UUID;

public interface PropertyTypeService {
    List<PropertyTypeResponse> list();
    PropertyTypeResponse create(PropertyTypeRequest request);
    PropertyTypeResponse update(UUID id, PropertyTypeRequest request);
    void delete(UUID id);
}
