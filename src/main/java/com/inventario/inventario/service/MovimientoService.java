package com.inventario.inventario.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.inventario.inventario.model.MovimientoInventario;
import com.inventario.inventario.model.TipoMovimiento;
import com.inventario.inventario.repository.BodegaRepository;
import com.inventario.inventario.repository.MovimientoInventarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MovimientoService {

    private final MovimientoInventarioRepository movimientoRepository; // Servicio para manejar los movimientos de inventario
    private final BodegaRepository bodegaRepository; // Servicio para manejar las bodegas

    public boolean registrarSalida(Long productId, int quantity, Long bodegaId, String reference){
        // Lógica para registrar la salida de inventario
        // Aquí se podría llamar al servicio de inventario para descontar el stock
        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setProductId(productId);
        movimiento.setQuantity(quantity); // Cantidad negativa para salida
        movimiento.setBodega(bodegaRepository.findById(bodegaId).orElseThrow(() -> new RuntimeException("Bodega no encontrada")));
        movimiento.setType(TipoMovimiento.SALIDA); // "SALIDA"
        movimiento.setReference(reference); // Referencia adicional (por ejemplo, número de orden o factura)
        movimientoRepository.save(movimiento);
        return true; // Retorna true si se registró correctamente, false en caso contrario
    }

    public boolean registrarEntrada(Long productId, int quantity, Long bodegaId, String reference){
        // Lógica para registrar la entrada de inventario
        // Aquí se podría llamar al servicio de inventario para aumentar el stock
        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setProductId(productId);
        movimiento.setQuantity(quantity); // Cantidad positiva para entrada
        movimiento.setBodega(bodegaRepository.findById(bodegaId).orElseThrow(() -> new RuntimeException("Bodega no encontrada")));
        movimiento.setType(TipoMovimiento.ENTRADA); // "ENTRADA"
        movimiento.setReference(reference); // Referencia adicional (por ejemplo, número de orden o factura)
        movimientoRepository.save(movimiento);
        return true; // Retorna true si se registró correctamente, false en caso contrario
    }

    public List<MovimientoInventario> obtenerKardexProducto(Long productId, Long bodegaId) {
        // Lógica para obtener el kardex de un producto en una bodega específica

        return movimientoRepository.findByProductIdAndBodegaId(productId, bodegaId);
    }
}
