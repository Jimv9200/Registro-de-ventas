package com.inventario.inventario.controller;


import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.inventario.inventario.dto.BodegaRequestDTO;
import com.inventario.inventario.dto.BodegaResponseDTO;
import com.inventario.inventario.service.BodegaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/bodegas")
@RequiredArgsConstructor
public class BodegaController {

    private final BodegaService bodegaService;

    @PostMapping
    public ResponseEntity<BodegaResponseDTO> crearBodega(@Valid @RequestBody BodegaRequestDTO bodega) {
         
        return ResponseEntity.status(HttpStatus.CREATED).body(bodegaService.crearBodega(bodega));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BodegaResponseDTO> obtenerBodegaPorId(@PathVariable Long id) {
        return ResponseEntity.ok(bodegaService.obtenerBodegaPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BodegaResponseDTO> actualizarBodega(@PathVariable Long id, @Valid @RequestBody BodegaRequestDTO bodega) {
        return ResponseEntity.ok(bodegaService.actualizarBodega(id, bodega));
    }

    @GetMapping
    public ResponseEntity<List<BodegaResponseDTO>> listarBodegas() {
        return ResponseEntity.ok(bodegaService.listarBodegas());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarBodega(@PathVariable Long id) {
        bodegaService.eliminarBodega(id);
        return ResponseEntity.noContent().build();
    }
}
