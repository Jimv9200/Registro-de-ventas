package com.inventario.inventario.exception;

public class StockInsuficienteException extends RuntimeException{
    public StockInsuficienteException(Long productId, Long bodegaId) {
        super("Stock insuficiente para el producto: " + productId + " en la bodega: " + bodegaId);
    }
}
