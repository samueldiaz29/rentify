package com.inmuebles.inmuebles_api.dto;

public enum TenantContactChannel {
    EMAIL("Correo electrónico"),
    PHONE("Teléfono"),
    OTHER("Otro");

    private final String label;

    TenantContactChannel(String label) { this.label = label; }
    public String getLabel() { return label; }
}
