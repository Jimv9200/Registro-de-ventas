package com.inventario.inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntradaInventarioRequestDTO {
    private Long idProducto;
    private int quantity;
    private Long bodegaId;
    private Long proveedorId;

    
}
