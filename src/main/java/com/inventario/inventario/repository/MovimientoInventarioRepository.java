package com.inventario.inventario.repository;

import java.sql.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import com.inventario.inventario.model.MovimientoInventario;

@Repository
public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {
    List<MovimientoInventario> findByProductIdAndBodegaId(Long productId, Long bodegaId);
    List<MovimientoInventario> findByBodegaId(Long bodegaId);
    List<MovimientoInventario> findByProductId(Long productId);

    @Query("SELECT COALESCE(sum(m.quantity), 0) FROM MovimientoInventario m WHERE m.productId = :productId AND m.bodega.id = :bodegaId AND m.type = 'SALIDA'")
    Long sumSalidasByProductIdAndBodegaId(@Param("productId") Long productId, @Param("bodegaId") Long bodegaId);

    @Query("SELECT COALESCE(sum(m.quantity), 0) FROM MovimientoInventario m WHERE m.productId = :productId AND m.bodega.id = :bodegaId AND m.type = 'ENTRADA'")
    Long sumEntradasByProductIdAndBodegaId(@Param("productId") Long productId, @Param("bodegaId") Long bodegaId);

    List<MovimientoInventario> findByProductIdAndBodegaIdAndFechaMovimientoBetween(Long productId, Long bodegaId, Date startDate, Date endDate);

    Page<MovimientoInventario> findByBodegaId(Long bodegaId, Pageable pageable);
}
