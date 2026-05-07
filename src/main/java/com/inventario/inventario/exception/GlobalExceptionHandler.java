package com.inventario.inventario.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.inventario.inventario.dto.ErrorResponseDTO;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // Un método pequeñito de ayuda para sacar la fecha actual en texto
    private String obtenerFechaActual() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    // 1
    @ExceptionHandler(StockInsuficienteException.class)
    public ResponseEntity<ErrorResponseDTO> handleStockInsuficiente(StockInsuficienteException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                ex.getMessage(),
                "STOCK_INSUFICIENTE",
                obtenerFechaActual());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    // 2
    @ExceptionHandler(BodegaNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleBodegaNotFound(BodegaNotFoundException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                ex.getMessage(),
                "BODEGA_NO_ENCONTRADA",
                obtenerFechaActual());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    // 3
    @ExceptionHandler(ProveedorNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleProveedorNotFound(ProveedorNotFoundException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                ex.getMessage(),
                "PROVEEDOR_NO_ENCONTRADO",
                obtenerFechaActual());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    // 4
    @ExceptionHandler(TransferenciaInvalidaException.class)
    public ResponseEntity<ErrorResponseDTO> handleTransferenciaInvalida(TransferenciaInvalidaException ex) {
        ErrorResponseDTO error = new ErrorResponseDTO(
                ex.getMessage(),
                "TRANSFERENCIA_INVALIDA",
                obtenerFechaActual());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    // 5
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDTO> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {

        ErrorResponseDTO error = new ErrorResponseDTO(
                "El valor enviado en la URL no es válido. Por favor, verifica que los IDs sean números.",
                "PARAMETRO_INVALIDO",
                obtenerFechaActual());

        // Devolvemos un código 400 (El cliente se equivocó)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    //6
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidationErrors(
            MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ErrorResponseDTO(mensaje, "VALIDACION_FALLIDA", obtenerFechaActual()));
    }

    // 7
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGenericException(Exception ex) {

        // ¡LA LÍNEA CLAVE PARA EL DESARROLLADOR!
        // Esto imprime el error real en tu consola de VS Code/IntelliJ
        log.error("Error no manejado: {}", ex.getMessage(), ex);

        ErrorResponseDTO error = new ErrorResponseDTO(
                "Ocurrió un error interno en el servidor. Comunícate con soporte.",
                "ERROR_INTERNO",
                obtenerFechaActual());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

}