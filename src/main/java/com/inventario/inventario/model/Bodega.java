package com.inventario.inventario.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity // Fundamental: Le dice a Spring que esto es una tabla en la BD
@Table(name = "bodegas") // Le da un nombre en plural a tu tabla
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Getter
@Setter
public class Bodega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    @EqualsAndHashCode.Include
    private Long id; 

    @Column(nullable = false)
    private String name; 

    @Column(nullable = false)
    private String location; 
    @Column(nullable = false)
    private String address; 

    @Column(nullable = false)
    private String tel;

    
    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean activo = true;
}