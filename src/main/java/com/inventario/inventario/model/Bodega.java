package com.inventario.inventario.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity // Fundamental: Le dice a Spring que esto es una tabla en la BD
@Table(name = "bodegas") // Le da un nombre en plural a tu tabla
@Data // Magia de Lombok: crea Getters, Setters y toString automáticamente
@NoArgsConstructor
@AllArgsConstructor
public class Bodega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    private Long id; // Auto-incremental limpio (1, 2, 3...)

    @Column(nullable = false)
    private String name; // Ahora sí coincide con el JSON

    private String location; // Si quieres mantener la ubicación separada, puedes hacerlo, pero no es obligatorio

    private String address; // Unificamos location y direccion aquí

    private String tel;

    // Buena práctica: al crear una bodega nueva, que por defecto esté activa
    private boolean isActivo = true; 
}