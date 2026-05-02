package com.inventario.inventario.service;

import org.springframework.stereotype.Service;

import com.inventario.inventario.model.Bodega;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BodegaService {
    public Bodega crearBodega(Bodega bodega) {
        // Lógica para crear una nueva bodega
        bodega.setName(bodega.getName());
        bodega.setLocation(bodega.getLocation());
        bodega.setDireccion(bodega.getDireccion());
        bodega.setTelefono(bodega.getTelefono());
        bodega.setActivo(bodega.isActivo());
        // Aquí deberías guardar la bodega en la base de datos usando un repositorio
        // bodegaRepository.save(bodega);
        return bodega; // Retorna la bodega creada si se guardó correctamente, null en caso contrario
    }
}
