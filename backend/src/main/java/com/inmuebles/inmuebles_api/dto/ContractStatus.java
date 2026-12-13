package com.inmuebles.inmuebles_api.dto;

public enum ContractStatus {
    DRAFT("Borrador"),
    ACTIVE("Activo"),
    TERMINATED("Terminado"),
    CANCELLED("Cancelado");

    private final String label;

    ContractStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
