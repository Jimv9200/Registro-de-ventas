package com.inventario.inventario.service;


import java.sql.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.inventario.inventario.dto.MovimientoResponseDTO;
import com.inventario.inventario.model.MovimientoInventario;
import com.inventario.inventario.model.TipoMovimiento;
import com.inventario.inventario.repository.BodegaRepository;
import com.inventario.inventario.repository.MovimientoInventarioRepository;

import jakarta.transaction.Transactional;

import org.springframework.data.domain.Page;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MovimientoService {

    private final MovimientoInventarioRepository movimientoRepository; // Servicio para manejar los movimientos de inventario
    private final BodegaRepository bodegaRepository; // Servicio para manejar las bodegas

    private MovimientoInventario registro(Long productId, int quantity, Long bodegaId, String reference, TipoMovimiento type){
        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setProductId(productId);
        Date fechaMovimiento = new Date(System.currentTimeMillis());
        movimiento.setFechaMovimiento(fechaMovimiento);
        movimiento.setQuantity(quantity); // Cantidad positiva para salida, el servicio de inventario se encargará de restarla del stock actual dependiendo el tipo de movimiento
        movimiento.setBodega(bodegaRepository.findById(bodegaId).orElseThrow(() -> new RuntimeException("Bodega no encontrada")));
        movimiento.setType(type); // "SALIDA" o "ENTRADA"
        movimiento.setReference(reference); // Referencia adicional (por ejemplo, número de orden o factura)
        
        MovimientoInventario savedMovimiento = movimientoRepository.save(movimiento);
        return (savedMovimiento);
        
    }

    public MovimientoResponseDTO registrarSalida(Long productId, int quantity, Long bodegaId, String reference){
        Long totalStock= movimientoRepository.sumEntradasByProductIdAndBodegaId(productId, bodegaId) - movimientoRepository.sumSalidasByProductIdAndBodegaId(productId, bodegaId);
        if(quantity > totalStock) {
            throw new RuntimeException("No hay suficiente stock para realizar la salida");
        }
        return mapearAResponse(registro(productId, quantity, bodegaId, reference, TipoMovimiento.SALIDA));
    }

    public MovimientoResponseDTO registrarEntrada(Long productId, int quantity, Long bodegaId, String reference){
            return mapearAResponse(registro(productId, quantity, bodegaId, reference, TipoMovimiento.ENTRADA));
            //
       
   }

    public List<MovimientoResponseDTO> obtenerMovimientosPorBodega(Long bodegaId) {
        // Lógica para obtener los movimientos de inventario de una bodega específica
        return movimientoRepository.findByBodegaId(bodegaId)
        .stream()
        .map(this::mapearAResponse)
        .collect(Collectors.toList());
    }

    public List<MovimientoResponseDTO> obtenerKardexProducto(Long productId, Long bodegaId) {
        // Lógica para obtener el kardex de un producto en una bodega específica

        return movimientoRepository.findByProductIdAndBodegaId(productId, bodegaId)
        .stream()
        .map(this::mapearAResponse)
        .collect(Collectors.toList());
    }

    public List<MovimientoResponseDTO> obtenerMovimientosPorFecha(Long productId, Long bodegaId, Date startDate, Date endDate) {
        // Lógica para obtener los movimientos de inventario de un producto en una bodega específica dentro de un rango de fechas
        return movimientoRepository.findByProductIdAndBodegaIdAndFechaMovimientoBetween(productId, bodegaId, startDate, endDate)
        .stream()
        .map(this::mapearAResponse)
        .collect(Collectors.toList());
    }

    public Page<MovimientoResponseDTO> obtenerMovimientosPorBodegaPaginado(Long bodegaId, int numeroPagina, int tamanoPagina) {
        
        // 1. Configuramos cómo queremos la página. 
        // Bonus: Le decimos que ordene por fecha descendente (los más recientes primero)
        Pageable pageable = PageRequest.of(numeroPagina, tamanoPagina, Sort.by("fechaMovimiento").descending());

        // 2. Vamos al repositorio a buscar "la piedra en bruto" paginada
        Page<MovimientoInventario> paginaEntidades = movimientoRepository.findByBodegaId(bodegaId, pageable);

        // 3. Traducimos la página entera de Entidades a DTOs usando .map()
        return paginaEntidades.map(this::mapearAResponse);
    }

    public MovimientoResponseDTO mapearAResponse(MovimientoInventario movimiento) {
        // Lógica para mapear un movimiento de inventario a un DTO de respuesta
        MovimientoResponseDTO response = new MovimientoResponseDTO();
        response.setFecha(movimiento.getFechaMovimiento().toString()); // Convertir Date a String
        response.setProductId(movimiento.getProductId());
        response.setQuantity(movimiento.getQuantity());
        response.setBodegaId(movimiento.getBodega().getId());
        response.setType(movimiento.getType());
        response.setReference(movimiento.getReference());
        // Aquí se podrían agregar más campos al DTO si es necesario
        return response;
    }

    @Transactional
    public void transferirStock(Long productId, int quantity, Long bodegaOrigenId, Long bodegaDestinoId, String reference) {
        // Lógica para transferir stock entre bodegas
        registrarSalida(productId, quantity, bodegaOrigenId, reference);
        registrarEntrada(productId, quantity, bodegaDestinoId, reference);
    }

    public long calcularStockActual(Long productId, Long bodegaId) {
        // Lógica para calcular el stock actual de un producto en una bodega específica
        Long totalEntradas = movimientoRepository.sumEntradasByProductIdAndBodegaId(productId, bodegaId);
        Long totalSalidas = movimientoRepository.sumSalidasByProductIdAndBodegaId(productId, bodegaId);
        return totalEntradas - totalSalidas;
    }
}
