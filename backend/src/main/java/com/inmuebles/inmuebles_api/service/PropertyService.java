package com.inmuebles.inmuebles_api.service;

import com.inmuebles.inmuebles_api.dto.PropertyCreateRequest;
import com.inmuebles.inmuebles_api.dto.PropertyPageResponse;
import com.inmuebles.inmuebles_api.dto.PropertyOptionsResponse;
import com.inmuebles.inmuebles_api.dto.PropertyResponse;
import com.inmuebles.inmuebles_api.dto.PropertyStatus;
import com.inmuebles.inmuebles_api.dto.PropertyUpdateRequest;

import java.util.UUID;

public interface PropertyService {
    PropertyResponse create(UUID ownerId, PropertyCreateRequest request);
    PropertyResponse update(UUID ownerId, UUID id, PropertyUpdateRequest request);
    PropertyResponse get(UUID ownerId, UUID id);
    PropertyPageResponse list(UUID ownerId, int page, int size, String search, PropertyStatus status);
    void delete(UUID ownerId, UUID id);
    PropertyOptionsResponse options();
}
