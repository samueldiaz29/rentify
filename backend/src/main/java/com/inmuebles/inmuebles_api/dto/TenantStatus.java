package com.inmuebles.inmuebles_api.dto;

public enum TenantStatus {
    ACTIVE("Activo"),
    WITHOUT_CONTRACT("Sin contrato activo"),
    INACTIVE("Inactivo");

    private final String label;

    TenantStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
