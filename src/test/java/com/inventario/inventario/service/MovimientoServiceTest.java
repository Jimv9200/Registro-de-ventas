package com.inventario.inventario.service;

import com.inventario.inventario.dto.MovimientoResponseDTO;
import com.inventario.inventario.exception.BodegaNotFoundException;
import com.inventario.inventario.exception.StockInsuficienteException;
import com.inventario.inventario.exception.TransferenciaInvalidaException;
import com.inventario.inventario.model.Bodega;
import com.inventario.inventario.model.MovimientoInventario;
import com.inventario.inventario.model.enums.TipoMovimiento;
import com.inventario.inventario.repository.BodegaRepository;
import com.inventario.inventario.repository.MovimientoInventarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovimientoServiceTest {

    @Mock
    private MovimientoInventarioRepository movimientoRepository;

    @Mock
    private BodegaRepository bodegaRepository;

    @InjectMocks
    private MovimientoService movimientoService;

    private Bodega bodega;
    private MovimientoInventario movimientoEntrada;
    private MovimientoInventario movimientoSalida;

    @BeforeEach
    void setUp() {
        bodega = new Bodega();
        bodega.setId(1L);
        bodega.setName("Bodega Central");
        bodega.setLocation("Norte");
        bodega.setAddress("Av. Principal #123");
        bodega.setTel("555-1234");
        bodega.setActivo(true);

        movimientoEntrada = new MovimientoInventario();
        movimientoEntrada.setId(1L);
        movimientoEntrada.setProductId(10L);
        movimientoEntrada.setQuantity(50L);
        movimientoEntrada.setBodega(bodega);
        movimientoEntrada.setType(TipoMovimiento.ENTRADA);
        movimientoEntrada.setFechaMovimiento(LocalDateTime.of(2026, 5, 1, 10, 0));
        movimientoEntrada.setReference("ORD-001");

        movimientoSalida = new MovimientoInventario();
        movimientoSalida.setId(2L);
        movimientoSalida.setProductId(10L);
        movimientoSalida.setQuantity(20L);
        movimientoSalida.setBodega(bodega);
        movimientoSalida.setType(TipoMovimiento.SALIDA);
        movimientoSalida.setFechaMovimiento(LocalDateTime.of(2026, 5, 2, 14, 0));
        movimientoSalida.setReference("ORD-002");
    }

    @Test
    @DisplayName("Registrar entrada exitosamente")
    void registrarEntrada_Success() {
        when(bodegaRepository.findById(1L)).thenReturn(Optional.of(bodega));
        when(movimientoRepository.save(any(MovimientoInventario.class))).thenReturn(movimientoEntrada);

        MovimientoResponseDTO result = movimientoService.registrarEntrada(10L, 50L, 1L, "ORD-001");

        assertNotNull(result);
        assertEquals(10L, result.getProductId());
        assertEquals(50L, result.getQuantity());
        assertEquals(1L, result.getBodegaId());
        assertEquals(TipoMovimiento.ENTRADA, result.getType());
        assertEquals("ORD-001", result.getReference());
        verify(movimientoRepository, times(1)).save(any(MovimientoInventario.class));
    }

    @Test
    @DisplayName("Registrar entrada - Bodega no encontrada")
    void registrarEntrada_BodegaNotFound() {
        when(bodegaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BodegaNotFoundException.class,
                () -> movimientoService.registrarEntrada(10L, 50L, 99L, "ORD-001"));
    }

    @Test
    @DisplayName("Registrar salida exitosamente")
    void registrarSalida_Success() {
        when(movimientoRepository.sumEntradasByProductIdAndBodegaId(10L, 1L, TipoMovimiento.ENTRADA)).thenReturn(100L);
        when(movimientoRepository.sumSalidasByProductIdAndBodegaId(10L, 1L, TipoMovimiento.SALIDA)).thenReturn(30L);
        when(bodegaRepository.findById(1L)).thenReturn(Optional.of(bodega));
        when(movimientoRepository.save(any(MovimientoInventario.class))).thenReturn(movimientoSalida);

        MovimientoResponseDTO result = movimientoService.registrarSalida(10L, 20L, 1L, "ORD-002");

        assertNotNull(result);
        assertEquals(10L, result.getProductId());
        assertEquals(20L, result.getQuantity());
        assertEquals(TipoMovimiento.SALIDA, result.getType());
        verify(movimientoRepository, times(1)).save(any(MovimientoInventario.class));
    }

    @Test
    @DisplayName("Registrar salida - Stock insuficiente")
    void registrarSalida_StockInsuficiente() {
        when(movimientoRepository.sumEntradasByProductIdAndBodegaId(10L, 1L, TipoMovimiento.ENTRADA)).thenReturn(50L);
        when(movimientoRepository.sumSalidasByProductIdAndBodegaId(10L, 1L, TipoMovimiento.SALIDA)).thenReturn(40L);

        StockInsuficienteException exception = assertThrows(StockInsuficienteException.class,
                () -> movimientoService.registrarSalida(10L, 20L, 1L, "ORD-002"));

        assertTrue(exception.getMessage().contains("Stock insuficiente"));
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Registrar salida - Bodega no encontrada")
    void registrarSalida_BodegaNotFound() {
        when(movimientoRepository.sumEntradasByProductIdAndBodegaId(10L, 99L, TipoMovimiento.ENTRADA)).thenReturn(100L);
        when(movimientoRepository.sumSalidasByProductIdAndBodegaId(10L, 99L, TipoMovimiento.SALIDA)).thenReturn(30L);
        when(bodegaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BodegaNotFoundException.class,
                () -> movimientoService.registrarSalida(10L, 5L, 99L, "ORD-003"));
    }

    @Test
    @DisplayName("Calcular stock actual - con entradas y salidas")
    void calcularStockActual_Success() {
        when(movimientoRepository.sumEntradasByProductIdAndBodegaId(10L, 1L, TipoMovimiento.ENTRADA)).thenReturn(100L);
        when(movimientoRepository.sumSalidasByProductIdAndBodegaId(10L, 1L, TipoMovimiento.SALIDA)).thenReturn(30L);

        long stock = movimientoService.calcularStockActual(10L, 1L);

        assertEquals(70L, stock);
    }

    @Test
    @DisplayName("Calcular stock actual - sin movimientos (null)")
    void calcularStockActual_NullMovements() {
        when(movimientoRepository.sumEntradasByProductIdAndBodegaId(10L, 1L, TipoMovimiento.ENTRADA)).thenReturn(null);
        when(movimientoRepository.sumSalidasByProductIdAndBodegaId(10L, 1L, TipoMovimiento.SALIDA)).thenReturn(null);

        long stock = movimientoService.calcularStockActual(10L, 1L);

        assertEquals(0L, stock);
    }

    @Test
    @DisplayName("Obtener movimientos por bodega")
    void obtenerMovimientosPorBodega_Success() {
        when(movimientoRepository.findByBodegaId(1L)).thenReturn(List.of(movimientoEntrada, movimientoSalida));

        List<MovimientoResponseDTO> result = movimientoService.obtenerMovimientosPorBodega(1L);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(TipoMovimiento.ENTRADA, result.get(0).getType());
        assertEquals(TipoMovimiento.SALIDA, result.get(1).getType());
    }

    @Test
    @DisplayName("Obtener movimientos por bodega - vacio")
    void obtenerMovimientosPorBodega_Empty() {
        when(movimientoRepository.findByBodegaId(1L)).thenReturn(List.of());

        List<MovimientoResponseDTO> result = movimientoService.obtenerMovimientosPorBodega(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Obtener kardex de producto")
    void obtenerKardexProducto_Success() {
        when(movimientoRepository.findByProductIdAndBodegaId(10L, 1L)).thenReturn(List.of(movimientoEntrada, movimientoSalida));

        List<MovimientoResponseDTO> result = movimientoService.obtenerKardexProducto(10L, 1L);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(10L, result.get(0).getProductId());
        assertEquals(1L, result.get(0).getBodegaId());
    }

    @Test
    @DisplayName("Obtener kardex de producto - vacio")
    void obtenerKardexProducto_Empty() {
        when(movimientoRepository.findByProductIdAndBodegaId(10L, 1L)).thenReturn(List.of());

        List<MovimientoResponseDTO> result = movimientoService.obtenerKardexProducto(10L, 1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Obtener movimientos por fecha")
    void obtenerMovimientosPorFecha_Success() {
        LocalDateTime start = LocalDateTime.of(2026, 5, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 5, 3, 23, 59);

        when(movimientoRepository.findByProductIdAndBodegaIdAndFechaMovimientoBetween(10L, 1L, start, end))
                .thenReturn(List.of(movimientoEntrada, movimientoSalida));

        List<MovimientoResponseDTO> result = movimientoService.obtenerMovimientosPorFecha(10L, 1L, start, end);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("Obtener movimientos por bodega paginado")
    void obtenerMovimientosPorBodegaPaginado_Success() {
        Page<MovimientoInventario> page = new PageImpl<>(List.of(movimientoEntrada, movimientoSalida));
        when(movimientoRepository.findByBodegaId(eq(1L), any(Pageable.class))).thenReturn(page);

        Page<MovimientoResponseDTO> result = movimientoService.obtenerMovimientosPorBodegaPaginado(1L, 0, 10);

        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals(1L, result.getContent().get(0).getBodegaId());
    }

    @Test
    @DisplayName("Transferir stock entre bodegas exitosamente")
    void transferirStock_Success() {
        Bodega bodegaDestino = new Bodega();
        bodegaDestino.setId(2L);
        bodegaDestino.setName("Bodega Sur");
        bodegaDestino.setLocation("Sur");
        bodegaDestino.setAddress("Calle Sur #456");
        bodegaDestino.setTel("555-5678");
        bodegaDestino.setActivo(true);

        when(movimientoRepository.sumEntradasByProductIdAndBodegaId(10L, 1L, TipoMovimiento.ENTRADA)).thenReturn(100L);
        when(movimientoRepository.sumSalidasByProductIdAndBodegaId(10L, 1L, TipoMovimiento.SALIDA)).thenReturn(30L);
        when(bodegaRepository.findById(1L)).thenReturn(Optional.of(bodega));
        when(bodegaRepository.findById(2L)).thenReturn(Optional.of(bodegaDestino));
        when(movimientoRepository.save(any(MovimientoInventario.class))).thenReturn(movimientoSalida);

        movimientoService.transferirStock(10L, 20L, 1L, 2L, "TRANS-001");

        verify(movimientoRepository, times(2)).save(any(MovimientoInventario.class));
    }

    @Test
    @DisplayName("Transferir stock - misma bodega origen y destino")
    void transferirStock_MismaBodega() {
        TransferenciaInvalidaException exception = assertThrows(TransferenciaInvalidaException.class,
                () -> movimientoService.transferirStock(10L, 20L, 1L, 1L, "TRANS-001"));

        assertTrue(exception.getMessage().contains("misma bodega"));
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Transferir stock - stock insuficiente en bodega origen")
    void transferirStock_StockInsuficiente() {
        when(movimientoRepository.sumEntradasByProductIdAndBodegaId(10L, 1L, TipoMovimiento.ENTRADA)).thenReturn(10L);
        when(movimientoRepository.sumSalidasByProductIdAndBodegaId(10L, 1L, TipoMovimiento.SALIDA)).thenReturn(5L);

        assertThrows(StockInsuficienteException.class,
                () -> movimientoService.transferirStock(10L, 20L, 1L, 2L, "TRANS-001"));
    }

    @Test
    @DisplayName("Transferir stock - bodega destino no encontrada")
    void transferirStock_BodegaDestinoNotFound() {
        when(movimientoRepository.sumEntradasByProductIdAndBodegaId(10L, 1L, TipoMovimiento.ENTRADA)).thenReturn(100L);
        when(movimientoRepository.sumSalidasByProductIdAndBodegaId(10L, 1L, TipoMovimiento.SALIDA)).thenReturn(30L);
        when(bodegaRepository.findById(1L)).thenReturn(Optional.of(bodega));
        when(bodegaRepository.findById(99L)).thenReturn(Optional.empty());
        when(movimientoRepository.save(any(MovimientoInventario.class))).thenReturn(movimientoSalida);

        assertThrows(BodegaNotFoundException.class,
                () -> movimientoService.transferirStock(10L, 20L, 1L, 99L, "TRANS-001"));
    }
}
