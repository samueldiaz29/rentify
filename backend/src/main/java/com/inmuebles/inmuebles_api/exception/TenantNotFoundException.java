package com.inmuebles.inmuebles_api.exception;

public class TenantNotFoundException extends RuntimeException {
    public TenantNotFoundException() { super("Inquilino no encontrado"); }
}
