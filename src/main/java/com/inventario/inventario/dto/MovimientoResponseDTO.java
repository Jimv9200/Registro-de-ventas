package com.inventario.inventario.dto;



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
    
    // EL TOQUE MAGICO: 
    // Como Laravel no tiene la base de datos de Bodegas (la tienes tú en Java), 
    // le mandamos de una vez el texto listo para pintar en pantalla.
    private String nombreBodega; // Ej: "Bodega Sede Centro"
}
