package com.inventario.inventario.dto;

import com.inventario.inventario.model.enums.TipoMovimiento;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoRequestDTO {

    @NotNull(message = "El ID del producto es obligatorio") @Positive(message = "El ID del producto debe ser un número positivo")
    private Long productId; // ID del producto

    @NotNull(message = "El tipo de movimiento es obligatorio")
    private TipoMovimiento type; // Tipo de movimiento: "ENTRADA" o "SALIDA"

    @NotNull(message = "La cantidad es obligatoria") @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private Long quantity;

    @NotNull(message = "El ID de la bodega es obligatorio") @Positive(message = "El ID de la bodega debe ser un número positivo")
    private Long bodegaId;

    @NotBlank(message = "La referencia es obligatoria") @Size(max = 255, message = "La referencia no puede exceder los 255 caracteres")
    private String reference;
}
