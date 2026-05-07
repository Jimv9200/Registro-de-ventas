package com.inventario.inventario.model;

import java.util.Map;


import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Proveedor {

    @Id
    private long id;
    private String name;
    private String contactInfo;
    @Column(nullable = false, unique = true)
    private String nit;
    @ElementCollection
    private Map<String, String> telephone;
    @Email
    private String email;
    private boolean active=true;


}
