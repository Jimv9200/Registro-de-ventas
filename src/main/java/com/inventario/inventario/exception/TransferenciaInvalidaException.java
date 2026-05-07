package com.inventario.inventario.exception;

public class TransferenciaInvalidaException extends RuntimeException {
    public TransferenciaInvalidaException() {
        super("No se pude transferir en la misma bodega");
    }

}
