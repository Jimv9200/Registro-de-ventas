package com.inventario.inventario.dto;



import com.inventario.inventario.model.TipoMovimiento;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoResponseDTO {
    private String fecha; // Ej: "2026-05-01 14:30"
    private String tipoMovimiento; // "ENTRADA" o "SALIDA"
    private int quantity; // Cantidad movida
    private String referencia;
    
    // ¡Lo que tú sugeriste, indispensable para saber qué se movió!
    private Long productId; 
    
    // Identificador de la bodega
    private Long bodegaId;

    private TipoMovimiento type; // Tipo de movimiento: "ENTRADA" o "SALIDA"

    private String reference;
    

}
