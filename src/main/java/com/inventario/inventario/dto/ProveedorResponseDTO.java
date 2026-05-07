package com.inventario.inventario.dto;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProveedorResponseDTO  {

    private long id;
    private String name;
    private String contactInfo;
    private String nit;
    private String telephone;
    private String email;

}
