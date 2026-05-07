package com.inventario.inventario.dto;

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
public class SalidaInventarioRequestDTO {
    @NotNull(message = "El ID del producto es obligatorio") @Positive(message = "El ID del producto debe ser un número positivo")
    private Long idProducto;
    @NotNull @Positive(message = "La cantidad debe ser un número positivo") @Min(value = 1, message = "La cantidad mínima es 1")
    private Long quantity;
    @NotNull(message = "El ID de la bodega es obligatorio") @Positive(message = "El ID de la bodega debe ser un número positivo")
    private Long bodegaId;
    @NotBlank(message = "La referencia es obligatoria") @Size(max = 255, message = "La referencia no puede tener más de 255 caracteres")
    private String reference;
    
}
