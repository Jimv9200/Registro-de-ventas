package com.inventario.inventario.exception;

import com.inventario.inventario.dto.ErrorResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler handler;

    @Test
    @DisplayName("Handle BodegaNotFoundException - 404")
    void handleBodegaNotFound() {
        BodegaNotFoundException ex = new BodegaNotFoundException(1L);

        ResponseEntity<ErrorResponseDTO> response = handler.handleBodegaNotFound(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("BODEGA_NO_ENCONTRADA", response.getBody().getCodigoError());
        assertEquals("Bodega con ID 1 no encontrada.", response.getBody().getMensaje());
        assertNotNull(response.getBody().getFecha());
    }

    @Test
    @DisplayName("Handle ProveedorNotFoundException - 404")
    void handleProveedorNotFound() {
        ProveedorNotFoundException ex = new ProveedorNotFoundException(5L);

        ResponseEntity<ErrorResponseDTO> response = handler.handleProveedorNotFound(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("PROVEEDOR_NO_ENCONTRADO", response.getBody().getCodigoError());
        assertEquals("Proveedor con ID 5 no encontrado.", response.getBody().getMensaje());
        assertNotNull(response.getBody().getFecha());
    }

    @Test
    @DisplayName("Handle StockInsuficienteException - 409")
    void handleStockInsuficiente() {
        StockInsuficienteException ex = new StockInsuficienteException(10L, 1L);

        ResponseEntity<ErrorResponseDTO> response = handler.handleStockInsuficiente(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("STOCK_INSUFICIENTE", response.getBody().getCodigoError());
        assertEquals("Stock insuficiente para el producto: 10 en la bodega: 1", response.getBody().getMensaje());
        assertNotNull(response.getBody().getFecha());
    }

    @Test
    @DisplayName("Handle TransferenciaInvalidaException - 400")
    void handleTransferenciaInvalida() {
        TransferenciaInvalidaException ex = new TransferenciaInvalidaException();

        ResponseEntity<ErrorResponseDTO> response = handler.handleTransferenciaInvalida(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("TRANSFERENCIA_INVALIDA", response.getBody().getCodigoError());
        assertEquals("No se pude transferir en la misma bodega", response.getBody().getMensaje());
        assertNotNull(response.getBody().getFecha());
    }

    @Test
    @DisplayName("Handle MethodArgumentTypeMismatchException - 400")
    void handleTypeMismatch() {
        MethodArgumentTypeMismatchException ex = mock(MethodArgumentTypeMismatchException.class);

        ResponseEntity<ErrorResponseDTO> response = handler.handleTypeMismatch(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("PARAMETRO_INVALIDO", response.getBody().getCodigoError());
        assertEquals("El valor enviado en la URL no es válido. Por favor, verifica que los IDs sean números.", response.getBody().getMensaje());
        assertNotNull(response.getBody().getFecha());
    }

    @Test
    @DisplayName("Handle MethodArgumentNotValidException - 400")
    void handleValidationErrors() {
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError1 = new FieldError("BodegaRequestDTO", "name", "name must not be blank");
        FieldError fieldError2 = new FieldError("BodegaRequestDTO", "tel", "tel must not be blank");

        when(bindingResult.getFieldErrors()).thenReturn(Arrays.asList(fieldError1, fieldError2));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ErrorResponseDTO> response = handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("VALIDACION_FALLIDA", response.getBody().getCodigoError());
        String mensaje = response.getBody().getMensaje();
        assertTrue(mensaje.contains("name"));
        assertTrue(mensaje.contains("tel"));
        assertNotNull(response.getBody().getFecha());
    }

    @Test
    @DisplayName("Handle Exception generica - 500")
    void handleGenericException() {
        RuntimeException ex = new RuntimeException("Something went wrong");

        ResponseEntity<ErrorResponseDTO> response = handler.handleGenericException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("ERROR_INTERNO", response.getBody().getCodigoError());
        assertEquals("Ocurrió un error interno en el servidor. Comunícate con soporte.", response.getBody().getMensaje());
        assertNotNull(response.getBody().getFecha());
    }
}
