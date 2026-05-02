package com.inventario.inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BodegaRequestDTO {
    private String name;
    private String location;
    private String direccion;
    private String telefono;
    private boolean activo;
}
