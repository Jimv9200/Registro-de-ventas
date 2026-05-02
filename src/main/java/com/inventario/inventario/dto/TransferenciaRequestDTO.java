package com.inventario.inventario.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferenciaRequestDTO {
    private Long idProducto;
    private int quantity;
    private Long BodegaOrigenId;
    private Long BodegaDestinoId;
    private String reference;
}
