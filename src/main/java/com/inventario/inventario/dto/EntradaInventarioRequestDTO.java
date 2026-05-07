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
public class EntradaInventarioRequestDTO {
    @NotNull(message = "El campo 'idProducto' no puede ser nulo") @Positive(message = "El campo 'idProducto' debe ser un número positivo")
    private Long idProducto;
    @NotNull(message = "El campo 'quantity' no puede ser nulo") @Min(value = 1, message = "El campo 'quantity' debe ser al menos 1")
    private Long quantity;
    @NotNull(message = "El campo 'bodegaId' no puede ser nulo") @Positive(message = "El campo 'bodegaId' debe ser un número positivo")
    private Long bodegaId;
    @NotNull(message = "El campo 'proveedorId' no puede ser nulo") @Positive(message = "El campo 'proveedorId' debe ser un número positivo")
    private Long proveedorId;
    @NotBlank(message = "El campo 'reference' no puede estar vacío") @Size(max = 255, message = "El campo 'reference' no puede tener más de 255 caracteres")
    private String reference; // Referencia adicional (por ejemplo, número de orden o factura)

    
}
