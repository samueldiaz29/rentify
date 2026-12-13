package com.inmuebles.inmuebles_api.dto;

public enum PropertyStatus {
    AVAILABLE("Disponible"),
    OCCUPIED("Ocupado");

    private final String label;

    PropertyStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
