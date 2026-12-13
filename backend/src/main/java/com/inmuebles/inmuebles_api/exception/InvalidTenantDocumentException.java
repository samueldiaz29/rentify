package com.inmuebles.inmuebles_api.exception;

public class InvalidTenantDocumentException extends RuntimeException {
    public InvalidTenantDocumentException() {
        super("Selecciona el tipo y el número de documento, o deja ambos vacíos");
    }
}
