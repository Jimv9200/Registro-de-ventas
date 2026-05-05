package com.inventario.inventario.controller;


import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;




import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/bodega")
@RequiredArgsConstructor
public class BodegaController {

/* 
    @PostMapping("/crear")
    public ResponseEntity<Bodega> crearBodega(@RequestBody Bodega bodega) {
         
        return ResponseEntity.ok(bodegaService.crearBodega(bodega));
    }

    @GetMapping("/listar")
    public ResponseEntity<List<Bodega>> listarBodegas() {
        return ResponseEntity.ok(bodegaService.listarBodegas());
    }

    @GetMapping("/saludo")
    public ResponseEntity<String> saludar() {
        return ResponseEntity.ok("¡Hola, mundo!");
    }*/
}
