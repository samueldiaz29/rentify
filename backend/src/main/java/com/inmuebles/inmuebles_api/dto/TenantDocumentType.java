package com.inmuebles.inmuebles_api.dto;

public enum TenantDocumentType {
    DNI("DNI"),
    CARNET_EXTRANJERIA("Carné de extranjería"),
    CPP("Carné de Permiso Temporal de Permanencia (CPP)"),
    PASAPORTE("Pasaporte"),
    CARNET_TEMPORAL_MIGRATORIO("Carné Temporal Migratorio"),
    CARNET_IDENTIDAD_MRE("Carné de identidad del Ministerio de Relaciones Exteriores"),
    CEDULA_IDENTIDAD("Cédula de identidad");

    private final String label;

    TenantDocumentType(String label) { this.label = label; }
    public String getLabel() { return label; }
}
