package com.inventario.inventario.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.inventario.inventario.dto.MovimientoResponseDTO;

import com.inventario.inventario.service.MovimientoService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/movimiento")
@RequiredArgsConstructor
public class MovimientoController {
    private final MovimientoService movimientoService;
    
    @GetMapping("/{idProducto}/{idBodega}")
    public ResponseEntity<List<MovimientoResponseDTO>> listarMovimientos(@PathVariable Long idProducto, @PathVariable Long idBodega) {
        /*List<MovimientoInventario> movimientos = movimientoService.obtenerKardexProducto(idProducto, idBodega);
        List<MovimientoResponseDTO> response = movimientos.stream()
            .map(movimiento -> new MovimientoResponseDTO(
                movimiento.getFechaMovimiento().toString(), // Convertir fecha a String
                movimiento.getType().toString(), // Convertir tipo de movimiento a String
                movimiento.getQuantity(),
                movimiento.getReference(),
                movimiento.getProductId(),
                movimiento.getBodega().getId(),
                movimiento.getBodega().getNombre() // Obtener el nombre de la bodega
            ))
            .toList();*/
        List<MovimientoResponseDTO> response = movimientoService.obtenerKardexProducto(idProducto, idBodega);
        return ResponseEntity.ok(response);
    }
}