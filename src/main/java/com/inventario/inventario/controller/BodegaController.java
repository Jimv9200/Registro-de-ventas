package com.inventario.inventario.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.inventario.inventario.model.Bodega;
import com.inventario.inventario.service.BodegaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/bodega")
@RequiredArgsConstructor
public class BodegaController {
    private final BodegaService bodegaService;

    @PostMapping("/crear")
    public ResponseEntity<Bodega> crearBodega(@RequestBody Bodega bodega) {
         
        return ResponseEntity.ok(bodegaService.crearBodega(bodega));
    }
}
