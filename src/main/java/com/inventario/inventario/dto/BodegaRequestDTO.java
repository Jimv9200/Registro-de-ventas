package com.inventario.inventario.dto;


import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BodegaRequestDTO {
    @NotBlank(message = "El campo 'name' no puede estar vacío") @Size(min = 3, max = 100, message = "El campo 'name' debe tener entre 3 y 100 caracteres")
    private String name;
    @NotBlank(message = "El campo 'location' no puede ser nulo") @Size(min = 3, max = 200, message = "El campo 'location' debe tener entre 3 y 200 caracteres")
    private String location;
    @NotBlank(message = "El campo 'address' no puede ser nulo")
    private String address;
    @NotBlank(message = "El campo 'tel' no puede ser nulo") 
    private String tel;

}
