package com.inmuebles.inmuebles_api.dto;

import java.util.List;

public record TenantDetailResponse(TenantResponse tenant, List<TenantContractResponse> contracts) { }
