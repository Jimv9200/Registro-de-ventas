package com.inventario.inventario.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.inventario.inventario.model.Bodega;
import com.inventario.inventario.model.Stock;
import com.inventario.inventario.repository.BodegaRepository;
import com.inventario.inventario.repository.StockRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InventarioService {

    private final StockRepository stockRepository;
    private final  BodegaRepository bodegaRepository; // Servicio para manejar las bodegas
    private final MovimientoService movimientoService; // Servicio para manejar los movimientos de inventario
    //private final ProveedorRepository proveedorRepository; // Servicio para manejar los proveedores

    public boolean guardarInventario(Long productId,  int quantity, Long bodegaId, Long proveedorId  ) {
        // Lógica para guardar el inventario
        
        Stock existingStock = stockRepository.findByProductIdAndBodegaId(productId, bodegaId).orElse(null);
        if(existingStock != null) {
            existingStock.setQuantity(existingStock.getQuantity() + quantity);
            stockRepository.save(existingStock);
            return true; // Se actualizó el stock existente
        }
        Stock stock = new Stock();
        stock.setProductId(productId);
        stock.setQuantity(quantity);
        Bodega bodega = bodegaRepository.findById(bodegaId).orElseThrow(() -> new RuntimeException("Bodega no encontrada"));
        stock.setBodega(bodega);
      
        stockRepository.save(stock);
        movimientoService.registrarEntrada(productId, quantity, bodegaId, "COMPRA"); // Registrar la entrada en el movimiento de inventario
        return true; // Retorna true si se guardó correctamente, false en caso contrario
    }

    @Transactional
    public boolean descontarStock(Long productId, int quantity, Long bodegaId) {
        // Lógica para eliminar el inventario
        Stock existingStock = stockRepository.findByProductIdAndBodegaId(productId, bodegaId).orElse(null);
        if(existingStock != null && existingStock.getQuantity() >= quantity) {
            existingStock.setQuantity(existingStock.getQuantity() - quantity);
            stockRepository.save(existingStock);
            movimientoService.registrarSalida(productId, quantity, bodegaId, "VENTA"); // Registrar la salida en el movimiento de inventario
            return true; // Se actualizó el stock existente
        }
        return false; // No se pudo eliminar el inventario (stock insuficiente o no encontrado)
    }

    @Transactional
    public boolean transferirStock(Long productId, int quantity, Long bodegaOrigenId, Long bodegaDestinoId) {
        // Lógica para transferir el inventario entre bodegas
        if(descontarStock(productId, quantity, bodegaOrigenId)) {
            return guardarInventario(productId, quantity, bodegaDestinoId, null); // Asumiendo que no se necesita proveedor para la transferencia
        }
        return false; // No se pudo transferir el stock (stock insuficiente o no encontrado en la bodega de origen)
    }

    public int consultarDisponibilidad(Long productId, Long bodegaId) {
        // Lógica para consultar la disponibilidad del inventario
        Stock existingStock = stockRepository.findByProductIdAndBodegaId(productId, bodegaId).orElse(null);
        int availableQuantity = existingStock != null ? existingStock.getQuantity() : 0;
        return availableQuantity; // Retorna la cantidad disponible, 0 en caso contrario
    }

}
