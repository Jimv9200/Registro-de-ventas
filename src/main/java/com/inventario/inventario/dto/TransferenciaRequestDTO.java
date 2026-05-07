package com.inventario.inventario.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferenciaRequestDTO {
    @NotNull(message = "El ID del producto es obligatorio") @Positive(message = "El ID del producto debe ser un número positivo")
    private Long idProducto;
    @NotNull(message = "La cantidad es obligatoria") @Min(value = 1, message = "La cantidad mínima es 1")
    private Long quantity;
    @NotNull(message = "El ID de la bodega de origen es obligatorio") @Positive(message = "El ID de la bodega de origen debe ser un número positivo")
    private Long bodegaOrigenId;
    @NotNull(message = "El ID de la bodega de destino es obligatorio") @Positive(message = "El ID de la bodega de destino debe ser un número positivo")
    private Long bodegaDestinoId;
    @NotBlank(message = "La referencia es obligatoria")
    private String reference;
}
