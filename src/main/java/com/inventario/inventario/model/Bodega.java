package com.inventario.inventario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Bodega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Usamos UUID para el ID
    private Long id; // Usamos un String para el ID, ya que es un UUID    
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String location;
    private String direccion;
    private String telefono;
    private boolean activo;

}
