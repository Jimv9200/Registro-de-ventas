package com.inventario.inventario.service;


import java.sql.Date;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.inventario.inventario.dto.MovimientoResponseDTO;
import com.inventario.inventario.exception.BodegaNotFoundException;
import com.inventario.inventario.exception.StockInsuficienteException;
import com.inventario.inventario.exception.TransferenciaInvalidaException;
import com.inventario.inventario.model.MovimientoInventario;
import com.inventario.inventario.model.enums.TipoMovimiento;
import com.inventario.inventario.repository.BodegaRepository;
import com.inventario.inventario.repository.MovimientoInventarioRepository;



import org.springframework.data.domain.Page;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MovimientoService {

    private final MovimientoInventarioRepository movimientoRepository; // Servicio para manejar los movimientos de inventario
    private final BodegaRepository bodegaRepository; // Servicio para manejar las bodegas

    private static final DateTimeFormatter FORMATO_FECHA = 
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private MovimientoInventario registro(Long productId, Long quantity, Long bodegaId, String reference, TipoMovimiento type){
        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setProductId(productId);
        movimiento.setFechaMovimiento(LocalDateTime.now()); // Fecha actual
        movimiento.setQuantity(quantity); // Cantidad positiva para salida, el servicio de inventario se encargará de restarla del stock actual dependiendo el tipo de movimiento
        movimiento.setBodega(bodegaRepository.findById(bodegaId).orElseThrow(() -> new BodegaNotFoundException(bodegaId)));
        movimiento.setType(type); // "SALIDA" o "ENTRADA"
        movimiento.setReference(reference); // Referencia adicional (por ejemplo, número de orden o factura)
        
        
        return (movimiento);
        
    }



    @Transactional
    public MovimientoResponseDTO registrarSalida(Long productId, Long quantity, Long bodegaId, String reference){
        Long totalStock= calcularStockActual(productId, bodegaId);
        if(quantity > totalStock) {
            throw new StockInsuficienteException(productId, bodegaId);
        }
        return mapearAResponse(movimientoRepository.save(registro(productId, quantity, bodegaId, reference, TipoMovimiento.SALIDA)));
    }

    @Transactional
    public MovimientoResponseDTO registrarEntrada(Long productId, Long quantity, Long bodegaId, String reference){
            return mapearAResponse(movimientoRepository.save(registro(productId, quantity, bodegaId, reference, TipoMovimiento.ENTRADA)));
            //
       
   }
    @Transactional(readOnly = true)
    public List<MovimientoResponseDTO> obtenerMovimientosPorBodega(Long bodegaId) {
        // Lógica para obtener los movimientos de inventario de una bodega específica
        return movimientoRepository.findByBodegaId(bodegaId)
        .stream()
        .map(this::mapearAResponse)
        .toList();
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponseDTO> obtenerKardexProducto(Long productId, Long bodegaId) {
        // Lógica para obtener el kardex de un producto en una bodega específica

        return movimientoRepository.findByProductIdAndBodegaId(productId, bodegaId)
        .stream()
        .map(this::mapearAResponse)
        .toList();
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponseDTO> obtenerMovimientosPorFecha(Long productId, Long bodegaId, LocalDateTime startDate, LocalDateTime endDate) {
        // Lógica para obtener los movimientos de inventario de un producto en una bodega específica dentro de un rango de fechas
        return movimientoRepository.findByProductIdAndBodegaIdAndFechaMovimientoBetween(productId, bodegaId, startDate, endDate)
        .stream()
        .map(this::mapearAResponse)
        .toList();
    }

    @Transactional(readOnly = true)
    public Page<MovimientoResponseDTO> obtenerMovimientosPorBodegaPaginado(Long bodegaId, int numeroPagina, int tamanoPagina) {
        
        // 1. Configuramos cómo queremos la página. 
        // Bonus: Le decimos que ordene por fecha descendente (los más recientes primero)
        Pageable pageable = PageRequest.of(numeroPagina, tamanoPagina, Sort.by("fechaMovimiento").descending());

        // 2. Vamos al repositorio a buscar "la piedra en bruto" paginada
        Page<MovimientoInventario> paginaEntidades = movimientoRepository.findByBodegaId(bodegaId, pageable);

        // 3. Traducimos la página entera de Entidades a DTOs usando .map()
        return paginaEntidades.map(this::mapearAResponse);
    }

    private MovimientoResponseDTO mapearAResponse(MovimientoInventario movimiento) {
        // Lógica para mapear un movimiento de inventario a un DTO de respuesta
        MovimientoResponseDTO response = new MovimientoResponseDTO();
        response.setFecha(movimiento.getFechaMovimiento().format(FORMATO_FECHA)); // Convertir LocalDateTime a String
        response.setProductId(movimiento.getProductId());
        response.setQuantity(movimiento.getQuantity());
        response.setBodegaId(movimiento.getBodega().getId());
        response.setType(movimiento.getType());
        response.setReference(movimiento.getReference());
        // Aquí se podrían agregar más campos al DTO si es necesario
        return response;
    }

    @Transactional
    public void transferirStock(Long productId, Long quantity, Long bodegaOrigenId, Long bodegaDestinoId, String reference) {
        // Lógica para transferir stock entre bodegas
        if(bodegaOrigenId.equals(bodegaDestinoId)) {
            throw new TransferenciaInvalidaException();
        }
        registrarSalida(productId, quantity, bodegaOrigenId, reference);
        registrarEntrada(productId, quantity, bodegaDestinoId, reference);
    }

    @Transactional(readOnly = true)
    public long calcularStockActual(Long productId, Long bodegaId) {
        // Lógica para calcular el stock actual de un producto en una bodega específica
        Long totalEntradas = movimientoRepository.sumEntradasByProductIdAndBodegaId(productId, bodegaId, TipoMovimiento.ENTRADA);
        Long totalSalidas = movimientoRepository.sumSalidasByProductIdAndBodegaId(productId, bodegaId, TipoMovimiento.SALIDA);
        return (totalEntradas != null ? totalEntradas : 0L)-(totalSalidas  != null ? totalSalidas  : 0L);
    }
}
