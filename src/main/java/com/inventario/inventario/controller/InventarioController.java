package com.inventario.inventario.controller;

import org.apache.catalina.connector.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.inventario.inventario.model.Stock;
import com.inventario.inventario.service.InventarioService;

import com.inventario.inventario.dto.EntradaInventarioRequestDTO;
import com.inventario.inventario.dto.SalidaInventarioRequestDTO;
import com.inventario.inventario.dto.TransferenciaRequestDTO;
import jakarta.persistence.criteria.CriteriaBuilder.In;
import lombok.RequiredArgsConstructor;
@RestController
@RequestMapping("/api/v1/inventario")
@RequiredArgsConstructor
public class InventarioController {

    private final InventarioService inventarioService;
    

    @PostMapping("/entrada")
    public ResponseEntity<String> entradaInventario(@RequestBody EntradaInventarioRequestDTO request) {
        boolean success = inventarioService.guardarInventario(
            request.getProveedorId(), 
            request.getQuantity(), 
            request.getProveedorId(), 
            request.getProveedorId());
        if (success) {
            return ResponseEntity.ok("Entrada de inventario registrada exitosamente");
        }
        return ResponseEntity.badRequest().body("Error al registrar la entrada de inventario");
    }

    @PostMapping("/salida")
    public ResponseEntity<String> registrarSalida(@RequestBody SalidaInventarioRequestDTO request) {
        boolean success = inventarioService.descontarStock(
            request.getIdProducto(), 
            request.getQuantity(), 
            request.getBodegaId(),
        );
        if (success) {
            return ResponseEntity.ok("Salida de inventario registrada exitosamente");
        }
        return ResponseEntity.badRequest().body("Error al registrar la salida de inventario");
    }

    @PostMapping("/transferencia")
    public ResponseEntity<String> registrarTransferencia(@RequestBody TransferenciaRequestDTO request) {
        boolean success = inventarioService.transferirStock(
            request.getIdProducto(), 
            request.getQuantity(), 
            request.getBodegaOrigenId(),
            request.getBodegaDestinoId()
            );
        if (success) {
            return ResponseEntity.ok("Transferencia de inventario registrada exitosamente");
        }
        return ResponseEntity.badRequest().body("Error al registrar la transferencia de inventario");
    }

    @GetMapping("/disponibilidad/{idProducto}/{idBodega}")
    public ResponseEntity<Integer> consultarDisponibilidad(@PathVariable Long idProducto, @PathVariable Long idBodega) {
        int availableQuantity = inventarioService.consultarDisponibilidad(idProducto, idBodega);
        return ResponseEntity.ok(availableQuantity);
    }
}

