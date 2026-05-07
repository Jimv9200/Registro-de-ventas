package com.inventario.inventario.service;

import com.inventario.inventario.dto.ProveedorRequestDTO;
import com.inventario.inventario.dto.ProveedorResponseDTO;
import com.inventario.inventario.exception.ProveedorNotFoundException;
import com.inventario.inventario.model.Proveedor;
import com.inventario.inventario.repository.ProveedorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProveedorServiceTest {

    @Mock
    private ProveedorRepository proveedorRepository;

    @InjectMocks
    private ProveedorService proveedorService;

    private ProveedorRequestDTO requestDTO;
    private Proveedor proveedor;

    @BeforeEach
    void setUp() {
        requestDTO = new ProveedorRequestDTO();
        requestDTO.setName("Proveedor ABC");
        requestDTO.setContactInfo("Juan Perez");
        requestDTO.setNit("1234567890");
        requestDTO.setTelephone("555-1111");
        requestDTO.setEmail("contacto@abc.com");

        proveedor = new Proveedor();
        proveedor.setId(1L);
        proveedor.setName("Proveedor ABC");
        proveedor.setContactInfo("Juan Perez");
        proveedor.setNit("1234567890");
        proveedor.setTelephone("555-1111");
        proveedor.setEmail("contacto@abc.com");
        proveedor.setActivo(true);
    }

    @Test
    @DisplayName("Crear proveedor exitosamente")
    void crearProveedor_Success() {
        when(proveedorRepository.save(any(Proveedor.class))).thenReturn(proveedor);

        ProveedorResponseDTO result = proveedorService.crearProveedor(requestDTO);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Proveedor ABC", result.getName());
        assertEquals("Juan Perez", result.getContactInfo());
        assertEquals("1234567890", result.getNit());
        assertEquals("555-1111", result.getTelephone());
        assertEquals("contacto@abc.com", result.getEmail());
        verify(proveedorRepository, times(1)).save(any(Proveedor.class));
    }

    @Test
    @DisplayName("Obtener proveedor por ID exitosamente")
    void obtenerProveedorPorId_Success() {
        when(proveedorRepository.findById(1L)).thenReturn(Optional.of(proveedor));

        ProveedorResponseDTO result = proveedorService.obtenerProveedorPorId(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Proveedor ABC", result.getName());
        verify(proveedorRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Obtener proveedor por ID - Proveedor no encontrado")
    void obtenerProveedorPorId_NotFound() {
        when(proveedorRepository.findById(99L)).thenReturn(Optional.empty());

        ProveedorNotFoundException exception = assertThrows(
                ProveedorNotFoundException.class,
                () -> proveedorService.obtenerProveedorPorId(99L)
        );

        assertEquals("Proveedor con ID 99 no encontrado.", exception.getMessage());
        verify(proveedorRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Actualizar proveedor exitosamente")
    void actualizarProveedor_Success() {
        ProveedorRequestDTO updateRequest = new ProveedorRequestDTO();
        updateRequest.setName("Proveedor XYZ");
        updateRequest.setContactInfo("Maria Lopez");
        updateRequest.setNit("0987654321");
        updateRequest.setTelephone("555-2222");
        updateRequest.setEmail("contacto@xyz.com");

        when(proveedorRepository.findById(1L)).thenReturn(Optional.of(proveedor));

        ProveedorResponseDTO result = proveedorService.actualizarProveedor(1L, updateRequest);

        assertNotNull(result);
        assertEquals("Proveedor XYZ", result.getName());
        assertEquals("Maria Lopez", result.getContactInfo());
        assertEquals("0987654321", result.getNit());
        assertEquals("555-2222", result.getTelephone());
        assertEquals("contacto@xyz.com", result.getEmail());
        verify(proveedorRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Actualizar proveedor - Proveedor no encontrado")
    void actualizarProveedor_NotFound() {
        when(proveedorRepository.findById(99L)).thenReturn(Optional.empty());

        ProveedorNotFoundException exception = assertThrows(
                ProveedorNotFoundException.class,
                () -> proveedorService.actualizarProveedor(99L, requestDTO)
        );

        assertEquals("Proveedor con ID 99 no encontrado.", exception.getMessage());
    }

    @Test
    @DisplayName("Eliminar proveedor exitosamente")
    void eliminarProveedor_Success() {
        when(proveedorRepository.findById(1L)).thenReturn(Optional.of(proveedor));

        proveedorService.eliminarProveedor(1L);

        verify(proveedorRepository, times(1)).findById(1L);
        verify(proveedorRepository, times(1)).delete(proveedor);
    }

    @Test
    @DisplayName("Eliminar proveedor - Proveedor no encontrado")
    void eliminarProveedor_NotFound() {
        when(proveedorRepository.findById(99L)).thenReturn(Optional.empty());

        ProveedorNotFoundException exception = assertThrows(
                ProveedorNotFoundException.class,
                () -> proveedorService.eliminarProveedor(99L)
        );

        assertEquals("Proveedor con ID 99 no encontrado.", exception.getMessage());
        verify(proveedorRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Listar todos los proveedores")
    void listarProveedores_Success() {
        Proveedor proveedor2 = new Proveedor();
        proveedor2.setId(2L);
        proveedor2.setName("Proveedor DEF");
        proveedor2.setContactInfo("Carlos Ruiz");
        proveedor2.setNit("1122334455");
        proveedor2.setTelephone("555-3333");
        proveedor2.setEmail("contacto@def.com");
        proveedor2.setActivo(true);

        when(proveedorRepository.findAll()).thenReturn(List.of(proveedor, proveedor2));

        List<ProveedorResponseDTO> result = proveedorService.listarProveedores();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Proveedor ABC", result.get(0).getName());
        assertEquals("Proveedor DEF", result.get(1).getName());
        verify(proveedorRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Listar proveedores vacio cuando no hay registros")
    void listarProveedores_Empty() {
        when(proveedorRepository.findAll()).thenReturn(List.of());

        List<ProveedorResponseDTO> result = proveedorService.listarProveedores();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
