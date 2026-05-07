package com.inventario.inventario.model;

import com.inventario.inventario.model.enums.TipoMovimiento;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "movimientos_inventario")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MovimientoInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false)   
    private Long productId; 

    @Column(nullable = false) 
    private Long quantity; 

    @JoinColumn(name = "bodega_id", nullable = false)
    @ManyToOne
    private Bodega bodega; 

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoMovimiento type; 

    @Column(nullable = false)
    @CreationTimestamp
    private LocalDateTime fechaMovimiento; 

    @Column(nullable = false) 
    private String reference; 
}
