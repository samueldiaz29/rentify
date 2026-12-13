package com.inmuebles.inmuebles_api.exception;

public class ContractOverlapException extends RuntimeException {
    public ContractOverlapException() { super("Las fechas se solapan con otro contrato activo de este inmueble"); }
}
