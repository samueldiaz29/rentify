package com.inmuebles.inmuebles_api.exception;

public class PropertyTypeNotFoundException extends RuntimeException {
    public PropertyTypeNotFoundException() {
        super("El tipo de inmueble indicado no existe");
    }
}
