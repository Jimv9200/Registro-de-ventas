package com.inventario.inventario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Ahora MySQL lo hace autoincremental
    private Long id;
    
    // Como el catálogo está en otro microservicio, guardamos el ID como referencia nomás
    @Column(nullable = false)
    private Long productId; 
    
    @Column(nullable = false)
    private int quantity;
    @ManyToOne
    @JoinColumn(name = "bodega_id", nullable = false) // Clave foránea a la tabla Bodega    
    private Bodega bodega; // Referencia a la bodega donde se encuentra el stock

    @JoinColumn(name = "proveedor_id", nullable = false) // Clave foránea a la tabla Proveedor
    @ManyToOne
    private Proveedor proveedor; // Referencia al proveedor del producto

}