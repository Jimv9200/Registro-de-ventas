package com.inventario.inventario.service;


import java.util.List;

import org.springframework.stereotype.Service;

import com.inventario.inventario.dto.BodegaRequestDTO;
import com.inventario.inventario.dto.BodegaResponseDTO;
import com.inventario.inventario.exception.BodegaNotFoundException;
import com.inventario.inventario.model.Bodega;
import com.inventario.inventario.repository.BodegaRepository;
import org.springframework.transaction.annotation.Transactional;


import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BodegaService {

    private final BodegaRepository bodegaRepository; 

    @Transactional
    public BodegaResponseDTO crearBodega(BodegaRequestDTO bodega) {
        Bodega nuevaBodega = construirBodega(bodega);
        Bodega savedBodega= bodegaRepository.save(nuevaBodega);
        return mapearAResponse(savedBodega); 
    }

    @Transactional(readOnly = true)
    public BodegaResponseDTO obtenerBodegaPorId(Long id) {
        Bodega bodega = bodegaRepository.findById(id)
                .orElseThrow(() -> new BodegaNotFoundException(id));
        return mapearAResponse(bodega);
    }

    private Bodega construirBodega(BodegaRequestDTO bodega) {
        Bodega nuevaBodega = new Bodega();
        nuevaBodega.setName(bodega.getName());
        nuevaBodega.setAddress(bodega.getAddress());
        nuevaBodega.setTel(bodega.getTel());
        nuevaBodega.setActivo(true);
        nuevaBodega.setLocation(bodega.getLocation());
        nuevaBodega.setActivo(true);
        return nuevaBodega;
    }

    @Transactional
    public void eliminarBodega(Long id) {
       
        Bodega bodega = bodegaRepository.findById(id)
                .orElseThrow(() -> new BodegaNotFoundException(id));

        
        bodega.setActivo(false);

        
        
    }

    @Transactional
    public BodegaResponseDTO actualizarBodega(Long id, BodegaRequestDTO bodega) {
        // Lógica para actualizar una bodega existente
        Bodega bodegaExistente = bodegaRepository.findById(id)
                .orElseThrow(() -> new BodegaNotFoundException(id));

        bodegaExistente.setName(bodega.getName());
        bodegaExistente.setAddress(bodega.getAddress());
        bodegaExistente.setTel(bodega.getTel());
        

        
        return mapearAResponse(bodegaExistente); 
    }

    @Transactional(readOnly = true)
    public List<BodegaResponseDTO> listarBodegas() {
        return bodegaRepository.findAll().stream().map(this::mapearAResponse).toList(); 
    }

    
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
