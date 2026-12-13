package com.inmuebles.inmuebles_api.dto;

import java.util.UUID;

public record TenantOptionResponse(UUID id, String fullName, String email) { }
