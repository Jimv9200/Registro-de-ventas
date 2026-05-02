package com.inventario.inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SalidaInventarioRequestDTO {
    private Long idProducto;
    private int quantity;
    private Long BodegaId;
    private String reference;
    
}
