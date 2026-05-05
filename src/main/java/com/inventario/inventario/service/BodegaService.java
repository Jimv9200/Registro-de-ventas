package com.inventario.inventario.service;


import java.util.List;

import org.springframework.stereotype.Service;

import com.inventario.inventario.dto.BodegaRequestDTO;
import com.inventario.inventario.dto.BodegaResponseDTO;
import com.inventario.inventario.model.Bodega;
import com.inventario.inventario.repository.BodegaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BodegaService {

    private final BodegaRepository bodegaRepository; // Asegúrate de tener un repositorio para manejar la persistencia

    public BodegaResponseDTO crearBodega(BodegaRequestDTO bodega) {
        // Lógica para crear una nueva bodega
        Bodega nuevaBodega = new Bodega();
        nuevaBodega.setName(bodega.getName());
        nuevaBodega.setAddress(bodega.getAddress());
        nuevaBodega.setTel(bodega.getTel());
        // nuevaBodega.setIsActivo(bodega.isIsActivo()); // Si deseas establecer el estado activo, puedes hacerlo aquí
        // Aquí deberías guardar la bodega en la base de datos usando un repositorio
        Bodega savedBodega= bodegaRepository.save(nuevaBodega);
        return mapearAResponse(savedBodega); // Retorna la bodega creada si se guardó correctamente, null en caso contrario
    }

public void eliminarBodega(Long id) {
        // 1. Buscamos la bodega. Si no existe, lanzamos una excepción de inmediato.
        // Tu @RestControllerAdvice (El Depto. de Quejas) atrapará esto y devolverá el JSON de error.
        Bodega bodega = bodegaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se encontró la bodega con el ID proporcionado"));

        // 2. Aplicamos el Borrado Lógico en lugar de usar bodegaRepository.deleteById()
        bodega.setActivo(false);

        // 3. Guardamos los cambios
        bodegaRepository.save(bodega);
    }

   

    public List<BodegaResponseDTO> listarBodegas() {
        // Lógica para listar todas las bodegas
        // Aquí deberías obtener la lista de bodegas desde la base de datos usando un repositorio
        // return bodegaRepository.findAll();
        return bodegaRepository.findAll().stream().map(this::mapearAResponse).collect(java.util.stream.Collectors.toList()); // Retorna la lista real de bodegas
    }

    // Método auxiliar para no repetir código
    private BodegaResponseDTO mapearAResponse(Bodega bodega) {
        return new BodegaResponseDTO(
                bodega.getId(),
                bodega.getName(),
                bodega.getLocation(),
                bodega.getAddress(),
                bodega.getTel(),
                bodega.isActivo()
        );
    }
}
