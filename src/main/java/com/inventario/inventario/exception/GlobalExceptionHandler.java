package com.inventario.inventario.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.inventario.inventario.dto.ErrorResponseDTO;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Un método pequeñito de ayuda para sacar la fecha actual en texto
    private String obtenerFechaActual() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    // RED 1: Atrapa el error específico cuando en la URL mandan letras en vez de IDs numéricos
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDTO> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        
        ErrorResponseDTO error = new ErrorResponseDTO(
                "El valor enviado en la URL no es válido. Por favor, verifica que los IDs sean números.",
                "PARAMETRO_INVALIDO",
                obtenerFechaActual()
        );
        
        // Devolvemos un código 400 (El cliente se equivocó)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    // RED 2: La red de seguridad final (Atrapa CUALQUIER otro error no previsto)
    // RED 2: La red de seguridad final (Atrapa CUALQUIER otro error no previsto)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGenericException(Exception ex) {
        
        // ¡LA LÍNEA CLAVE PARA EL DESARROLLADOR! 
        // Esto imprime el error real en tu consola de VS Code/IntelliJ
        ex.printStackTrace(); 
        
        ErrorResponseDTO error = new ErrorResponseDTO(
                "Ocurrió un error interno en el servidor. Comunícate con soporte.",
                "ERROR_INTERNO",
                obtenerFechaActual()
        );
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}