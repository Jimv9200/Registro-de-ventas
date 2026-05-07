package com.inventario.inventario.exception;

public class BodegaNotFoundException extends RuntimeException {
    public BodegaNotFoundException(Long id) {
        super("Bodega con ID " + id + " no encontrada.");
    }

}
