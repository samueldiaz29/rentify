package com.inmuebles.inmuebles_api.service;

import com.inmuebles.inmuebles_api.dto.TenantCreateRequest;
import com.inmuebles.inmuebles_api.dto.TenantDetailResponse;
import com.inmuebles.inmuebles_api.dto.TenantPageResponse;
import com.inmuebles.inmuebles_api.dto.TenantOptionsPageResponse;
import com.inmuebles.inmuebles_api.dto.TenantResponse;
import com.inmuebles.inmuebles_api.dto.TenantStatus;
import com.inmuebles.inmuebles_api.dto.TenantUpdateRequest;

import java.util.UUID;

public interface TenantService {
    TenantResponse create(TenantCreateRequest request);
    TenantResponse update(UUID id, TenantUpdateRequest request);
    TenantDetailResponse get(UUID id);
    TenantPageResponse list(int page, int size, String search, TenantStatus status);
    TenantOptionsPageResponse options(int page, int size);
}
