package com.inventario.inventario.dto;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProveedorResponseDto  {

    private long id;
    private String name;
    private String contactInfo;
    private String nit;
    private Map<String, String> telephone;
    private String email;

}
