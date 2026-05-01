package com.inventario.inventario.model;

import java.sql.Date;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MovimientoInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Usamos UUID para el ID
    private Long id;
    @Column(nullable = false)   
    private Long productId; // ID del producto (referencia al catálogo)
    @Column(nullable = false)
    private int quantity; // Cantidad del movimiento (positiva para entradas, negativa para salidas)
    @Column(nullable = false)
    @ManyToOne
    private Bodega bodega; // ID de la bodega donde se realiza el movimiento
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoMovimiento type; // Tipo de movimiento: "ENTRADA" o "SALIDA"
    @Column(nullable = false)
    private Date timestamp; // Fecha y hora del movimiento
    @Column(nullable = true)
    private String reference; // Referencia adicional (por ejemplo, número de orden o factura)  

}
