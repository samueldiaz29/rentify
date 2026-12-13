package com.inmuebles.inmuebles_api.exception;

public class ContractReferenceConflictException extends RuntimeException {
    public ContractReferenceConflictException() { super("Ya existe un contrato con esa referencia en tu cartera"); }
}
