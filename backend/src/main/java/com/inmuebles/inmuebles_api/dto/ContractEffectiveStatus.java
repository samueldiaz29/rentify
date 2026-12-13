package com.inmuebles.inmuebles_api.dto;

public enum ContractEffectiveStatus {
    DRAFT("Borrador"),
    SCHEDULED("Programado"),
    ACTIVE("Activo"),
    EXPIRING("Por vencer"),
    EXPIRED("Vencido"),
    TERMINATED("Terminado"),
    CANCELLED("Cancelado");

    private final String label;

    ContractEffectiveStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
