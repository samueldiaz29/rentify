package com.inmuebles.inmuebles_api.exception;

public class PropertyNotFoundException extends RuntimeException {
    public PropertyNotFoundException() {
        super("Inmueble no encontrado");
    }
}
