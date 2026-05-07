package com.inventario.inventario.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.inventario.inventario.dto.ProveedorRequestDTO;
import com.inventario.inventario.dto.ProveedorResponseDto;
import com.inventario.inventario.service.ProveedorService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/proveedores")
@RequiredArgsConstructor
public class ProveedorController {

    private final ProveedorService proveedorService;

    @PostMapping
    public ResponseEntity<ProveedorResponseDto> crearProveedor(@Valid @RequestBody ProveedorRequestDTO proveedor) {
        return ResponseEntity.status(HttpStatus.CREATED).body(proveedorService.crearProveedor(proveedor));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProveedorResponseDto> actualizarProveedor(@PathVariable Long id, @Valid @RequestBody ProveedorRequestDTO proveedor) {
        return ResponseEntity.ok(proveedorService.actualizarProveedor(id, proveedor));
    }
    @GetMapping
    public ResponseEntity<List<ProveedorResponseDto>> listarProveedores() {
        List<ProveedorResponseDto> proveedores = proveedorService.listarProveedores();
        return ResponseEntity.ok(proveedores);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProveedorResponseDto> obtenerProveedorPorId(@PathVariable Long id) {
        ProveedorResponseDto proveedor = proveedorService.obtenerProveedorPorId(id);
        return ResponseEntity.ok(proveedor);    
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProveedor(@PathVariable Long id) {
        proveedorService.eliminarProveedor(id);
        return ResponseEntity.noContent().build();
    }

}
