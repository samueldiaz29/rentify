package com.inmuebles.inmuebles_api.dto;

import java.util.List;

public record ContractOptionsResponse(List<SelectOptionResponse> statuses, List<SelectOptionResponse> filters) { }
