package com.inmuebles.inmuebles_api.exception;

public class PropertyTypeInUseException extends RuntimeException {
    public PropertyTypeInUseException() {
        super("No se puede eliminar un tipo que está asignado a inmuebles");
    }
}
