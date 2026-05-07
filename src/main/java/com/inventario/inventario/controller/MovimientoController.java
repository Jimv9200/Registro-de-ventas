package com.inventario.inventario.controller;

import java.time.LocalDateTime;
import java.util.List;


import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.inventario.inventario.dto.MovimientoRequestDTO;
import com.inventario.inventario.dto.MovimientoResponseDTO;
import com.inventario.inventario.dto.TransferenciaRequestDTO;
import com.inventario.inventario.service.MovimientoService;
import org.springframework.data.domain.Page;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/movimientos")
@RequiredArgsConstructor
public class MovimientoController {
    private final MovimientoService movimientoService;
    
    @PostMapping("/salida")
    public ResponseEntity<MovimientoResponseDTO> registrarSalida(@Valid @RequestBody MovimientoRequestDTO request) {
        MovimientoResponseDTO response = movimientoService.registrarSalida(request.getProductId(), request.getQuantity(), request.getBodegaId(), request.getReference());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/entrada")
    public ResponseEntity<MovimientoResponseDTO> registrarEntrada(@Valid @RequestBody MovimientoRequestDTO request) {
        MovimientoResponseDTO response = movimientoService.registrarEntrada(request.getProductId(), request.getQuantity(), request.getBodegaId(), request.getReference());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/bodega/{idBodega}")
    public ResponseEntity<List<MovimientoResponseDTO>> listarMovimientosPorBodega(@PathVariable Long idBodega) {
        List<MovimientoResponseDTO> movimientos = movimientoService.obtenerMovimientosPorBodega(idBodega);
        return ResponseEntity.status(HttpStatus.OK).body(movimientos);
    }

    @GetMapping("/kardex")
    public ResponseEntity<List<MovimientoResponseDTO>> listarMovimientosPorProducto(@RequestParam Long idProducto, @RequestParam Long idBodega) {
        List<MovimientoResponseDTO> movimientos = movimientoService.obtenerKardexProducto(idProducto, idBodega);
        return ResponseEntity.status(HttpStatus.OK).body(movimientos);
    }   

    @GetMapping("/fecha")
    public ResponseEntity<List<MovimientoResponseDTO>> listarMovimientosPorProductoYFecha(
        @RequestParam Long idProducto, 
        @RequestParam Long idBodega,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
            List<MovimientoResponseDTO> movimientos = movimientoService.obtenerMovimientosPorFecha(idProducto, idBodega, start, end);   
            return ResponseEntity.status(HttpStatus.OK).body(movimientos);
        }

    @GetMapping("/paginado")
    public ResponseEntity<Page<MovimientoResponseDTO>> listarMovimientosPaginados(
        @RequestParam Long idBodega,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
            Page<MovimientoResponseDTO> movimientos = movimientoService.obtenerMovimientosPorBodegaPaginado(idBodega, page, size);   
            return ResponseEntity.status(HttpStatus.OK).body(movimientos);
        }
    @PostMapping("/transferencia")
    public ResponseEntity<Void> transferirStock(@Valid @RequestBody TransferenciaRequestDTO request){   
        movimientoService.transferirStock(request.getProductId(), request.getQuantity(), request.getBodegaOrigenId(), request.getBodegaDestinoId(), request.getReference());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stock")
    public ResponseEntity<Long> calcularStockActual(@RequestParam Long productId, @RequestParam Long bodegaId) {
        Long stockActual = movimientoService.calcularStockActual(productId, bodegaId);
        return ResponseEntity.status(HttpStatus.OK).body(stockActual);
    }


}