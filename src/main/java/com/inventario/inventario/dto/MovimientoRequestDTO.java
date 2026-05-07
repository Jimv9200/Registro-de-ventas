package com.inventario.inventario.dto;

import com.inventario.inventario.model.enums.TipoMovimiento;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoRequestDTO {
    @NotNull(message = "El ID del producto es obligatorio")
    private Long productId; // ID del producto
    private TipoMovimiento type; // Tipo de movimiento: "ENTRADA" o "SALIDA"
    @NotNull(message = "La cantidad es obligatoria")
    private Long quantity; // Cantidad a mover
    @NotNull(message = "El ID de la bodega es obligatorio")
    private Long bodegaId; // ID de la bodega
    @NotNull(message = "La referencia es obligatoria")
    private String reference; // Referencia o motivo del movimiento
}
