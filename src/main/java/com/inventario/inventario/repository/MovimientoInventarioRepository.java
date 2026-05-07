package com.inventario.inventario.repository;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import com.inventario.inventario.model.MovimientoInventario;
import com.inventario.inventario.model.enums.TipoMovimiento;

@Repository
public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {
    List<MovimientoInventario> findByProductIdAndBodegaId(Long productId, Long bodegaId);
    List<MovimientoInventario> findByBodegaId(Long bodegaId);
    List<MovimientoInventario> findByProductId(Long productId);

    @Query("SELECT COALESCE(sum(m.quantity), 0) FROM MovimientoInventario m WHERE m.productId = :productId AND m.bodega.id = :bodegaId AND m.type = :type")
    Long sumSalidasByProductIdAndBodegaId(@Param("productId") Long productId, @Param("bodegaId") Long bodegaId, @Param("type") TipoMovimiento type);

    @Query("SELECT COALESCE(sum(m.quantity), 0) FROM MovimientoInventario m WHERE m.productId = :productId AND m.bodega.id = :bodegaId AND m.type = :type")
    Long sumEntradasByProductIdAndBodegaId(@Param("productId") Long productId, @Param("bodegaId") Long bodegaId, @Param("type") TipoMovimiento type);

    List<MovimientoInventario> findByProductIdAndBodegaIdAndFechaMovimientoBetween(Long productId, Long bodegaId, LocalDateTime startDate, LocalDateTime endDate);

    Page<MovimientoInventario> findByBodegaId(Long bodegaId, Pageable pageable);
}
