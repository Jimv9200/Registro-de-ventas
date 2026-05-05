package com.inventario.inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BodegaResponseDTO {
    private Long id;
    private String name;
    private String location;
    private String address;
    private String tel;
    private boolean isActivo;

}
