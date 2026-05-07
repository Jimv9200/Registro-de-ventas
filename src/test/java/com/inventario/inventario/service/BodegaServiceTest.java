package com.inventario.inventario.service;

import com.inventario.inventario.dto.BodegaRequestDTO;
import com.inventario.inventario.dto.BodegaResponseDTO;
import com.inventario.inventario.exception.BodegaNotFoundException;
import com.inventario.inventario.model.Bodega;
import com.inventario.inventario.repository.BodegaRepository;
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
class BodegaServiceTest {

    @Mock
    private BodegaRepository bodegaRepository;

    @InjectMocks
    private BodegaService bodegaService;

    private BodegaRequestDTO requestDTO;
    private Bodega bodega;

    @BeforeEach
    void setUp() {
        requestDTO = new BodegaRequestDTO();
        requestDTO.setName("Bodega Central");
        requestDTO.setLocation("Norte");
        requestDTO.setAddress("Av. Principal #123");
        requestDTO.setTel("555-1234");

        bodega = new Bodega();
        bodega.setId(1L);
        bodega.setName("Bodega Central");
        bodega.setLocation("Norte");
        bodega.setAddress("Av. Principal #123");
        bodega.setTel("555-1234");
        bodega.setActivo(true);
    }

    @Test
    @DisplayName("Crear bodega exitosamente")
    void crearBodega_Success() {
        when(bodegaRepository.save(any(Bodega.class))).thenReturn(bodega);

        BodegaResponseDTO result = bodegaService.crearBodega(requestDTO);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Bodega Central", result.getName());
        assertEquals("Av. Principal #123", result.getAddress());
        assertEquals("555-1234", result.getTel());
        assertTrue(result.isActivo());
        verify(bodegaRepository, times(1)).save(any(Bodega.class));
    }

    @Test
    @DisplayName("Obtener bodega por ID exitosamente")
    void obtenerBodegaPorId_Success() {
        when(bodegaRepository.findById(1L)).thenReturn(Optional.of(bodega));

        BodegaResponseDTO result = bodegaService.obtenerBodegaPorId(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Bodega Central", result.getName());
        verify(bodegaRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Obtener bodega por ID - Bodega no encontrada")
    void obtenerBodegaPorId_NotFound() {
        when(bodegaRepository.findById(99L)).thenReturn(Optional.empty());

        BodegaNotFoundException exception = assertThrows(
                BodegaNotFoundException.class,
                () -> bodegaService.obtenerBodegaPorId(99L)
        );

        assertEquals("Bodega con ID 99 no encontrada.", exception.getMessage());
        verify(bodegaRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Eliminar bodega exitosamente (soft delete)")
    void eliminarBodega_Success() {
        when(bodegaRepository.findById(1L)).thenReturn(Optional.of(bodega));

        bodegaService.eliminarBodega(1L);

        assertFalse(bodega.isActivo());
        verify(bodegaRepository, times(1)).findById(1L);
        verify(bodegaRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Eliminar bodega - Bodega no encontrada")
    void eliminarBodega_NotFound() {
        when(bodegaRepository.findById(99L)).thenReturn(Optional.empty());

        BodegaNotFoundException exception = assertThrows(
                BodegaNotFoundException.class,
                () -> bodegaService.eliminarBodega(99L)
        );

        assertEquals("Bodega con ID 99 no encontrada.", exception.getMessage());
    }

    @Test
    @DisplayName("Actualizar bodega exitosamente")
    void actualizarBodega_Success() {
        BodegaRequestDTO updateRequest = new BodegaRequestDTO();
        updateRequest.setName("Bodega Sur");
        updateRequest.setLocation("Sur");
        updateRequest.setAddress("Calle Secundaria #456");
        updateRequest.setTel("555-5678");

        when(bodegaRepository.findById(1L)).thenReturn(Optional.of(bodega));

        BodegaResponseDTO result = bodegaService.actualizarBodega(1L, updateRequest);

        assertNotNull(result);
        assertEquals("Bodega Sur", result.getName());
        assertEquals("Calle Secundaria #456", result.getAddress());
        assertEquals("555-5678", result.getTel());
        verify(bodegaRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Actualizar bodega - Bodega no encontrada")
    void actualizarBodega_NotFound() {
        when(bodegaRepository.findById(99L)).thenReturn(Optional.empty());

        BodegaNotFoundException exception = assertThrows(
                BodegaNotFoundException.class,
                () -> bodegaService.actualizarBodega(99L, requestDTO)
        );

        assertEquals("Bodega con ID 99 no encontrada.", exception.getMessage());
    }

    @Test
    @DisplayName("Listar todas las bodegas")
    void listarBodegas_Success() {
        Bodega bodega2 = new Bodega();
        bodega2.setId(2L);
        bodega2.setName("Bodega Norte");
        bodega2.setLocation("Norte");
        bodega2.setAddress("Av. Norte #789");
        bodega2.setTel("555-9012");
        bodega2.setActivo(true);

        when(bodegaRepository.findAll()).thenReturn(List.of(bodega, bodega2));

        List<BodegaResponseDTO> result = bodegaService.listarBodegas();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Bodega Central", result.get(0).getName());
        assertEquals("Bodega Norte", result.get(1).getName());
        verify(bodegaRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Listar bodegas vacio cuando no hay registros")
    void listarBodegas_Empty() {
        when(bodegaRepository.findAll()).thenReturn(List.of());

        List<BodegaResponseDTO> result = bodegaService.listarBodegas();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
