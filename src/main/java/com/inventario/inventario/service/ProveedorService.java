package com.inventario.inventario.service;


import java.util.List;


import org.springframework.stereotype.Service;

import com.inventario.inventario.dto.ProveedorRequestDTO;
import com.inventario.inventario.dto.ProveedorResponseDto;
import com.inventario.inventario.exception.ProveedorNotFoundException;
import com.inventario.inventario.model.Proveedor;
import com.inventario.inventario.repository.ProveedorRepository;

import org.springframework.transaction.annotation.Transactional;


import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProveedorService {

    private final ProveedorRepository proveedorRepository; 

    @Transactional
    public ProveedorResponseDto crearProveedor(ProveedorRequestDTO proveedor) {
  
        Proveedor nuevoProveedor = construirProveedor(proveedor);
        Proveedor savedProveedor = proveedorRepository.save(nuevoProveedor); 
        return mapearProveedor(savedProveedor); 
    }

    @Transactional
    public ProveedorResponseDto actualizarProveedor(Long id, ProveedorRequestDTO proveedor) {
        
        Proveedor proveedorExistente = proveedorRepository.findById(id)
                .orElseThrow(() -> new ProveedorNotFoundException(id));

        proveedorExistente.setName(proveedor.getName());
        proveedorExistente.setContactInfo(proveedor.getContactInfo());
        proveedorExistente.setNit(proveedor.getNit());
        proveedorExistente.setTelephone(proveedor.getTelephone());
        proveedorExistente.setEmail(proveedor.getEmail());

        
        return mapearProveedor(proveedorExistente); 
    }
    private Proveedor construirProveedor(ProveedorRequestDTO proveedor) {
        Proveedor nuevoProveedor = new Proveedor();
        nuevoProveedor.setName(proveedor.getName());
        nuevoProveedor.setContactInfo(proveedor.getContactInfo());
        nuevoProveedor.setNit(proveedor.getNit());
        nuevoProveedor.setTelephone(proveedor.getTelephone());
        nuevoProveedor.setEmail(proveedor.getEmail());
        return nuevoProveedor;
    }

    private ProveedorResponseDto mapearProveedor(Proveedor proveedor) {
        ProveedorResponseDto proveedorResponse = new ProveedorResponseDto();
        proveedorResponse.setId(proveedor.getId());
        proveedorResponse.setName(proveedor.getName());
        proveedorResponse.setContactInfo(proveedor.getContactInfo());
        proveedorResponse.setNit(proveedor.getNit());
        proveedorResponse.setTelephone(proveedor.getTelephone());
        proveedorResponse.setEmail(proveedor.getEmail());
        return proveedorResponse;
    }

    @Transactional(readOnly = true)
    public ProveedorResponseDto obtenerProveedorPorId(Long id) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new ProveedorNotFoundException(id));
        return mapearProveedor(proveedor);
    }
    @Transactional(readOnly = true)
    public List<ProveedorResponseDto> listarProveedores() {
        
        List<Proveedor> proveedores = proveedorRepository.findAll();
        return proveedores.stream()
                .map(this::mapearProveedor)
                .toList();
    }

    @Transactional
    public void eliminarProveedor(Long id) {
        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new ProveedorNotFoundException(id));
        proveedorRepository.delete(proveedor);
    }

}
