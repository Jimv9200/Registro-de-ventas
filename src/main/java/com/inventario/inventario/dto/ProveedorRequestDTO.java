package com.inventario.inventario.dto;

import java.util.Map;

import org.jspecify.annotations.Nullable;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProveedorRequestDTO {
    @NotBlank(message = "El nombre del proveedor es obligatorio") @Size(max = 255)
    private String name;
    @NotBlank @Size(max = 255)
    private String contactInfo;
    @Nullable
    private String nit;
    @NotBlank(message = "El teléfono del proveedor es obligatorio") @Size(max = 20)
    private String telephone;
    @Email @NotBlank(message = "El correo electrónico del proveedor es obligatorio")
    private String email;

}
