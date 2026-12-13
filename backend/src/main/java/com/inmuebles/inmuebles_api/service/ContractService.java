package com.inmuebles.inmuebles_api.service;

import com.inmuebles.inmuebles_api.dto.*;

import java.util.UUID;

public interface ContractService {
    ContractDetailResponse create(ContractCreateRequest request);
    ContractDetailResponse update(UUID id, ContractUpdateRequest request);
    ContractDetailResponse get(UUID id);
    ContractPageResponse list(int page, int size, String search, ContractEffectiveStatus status);
    ContractOptionsResponse options();
    String generateReference();
}
