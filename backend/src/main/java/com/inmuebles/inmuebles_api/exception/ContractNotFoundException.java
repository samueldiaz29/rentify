package com.inmuebles.inmuebles_api.exception;

public class ContractNotFoundException extends RuntimeException {
    public ContractNotFoundException() { super("Contrato no encontrado"); }
}
