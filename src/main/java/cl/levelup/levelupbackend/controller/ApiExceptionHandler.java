package cl.levelup.levelupbackend.controller;

import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public org.springframework.http.ResponseEntity<Map<String, String>> operacionRechazada(ResponseStatusException ex) {
        String mensaje = ex.getReason() == null ? "No se pudo completar la solicitud." : ex.getReason();
        return org.springframework.http.ResponseEntity.status(ex.getStatusCode()).body(Map.of("mensaje", mensaje));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> camposInvalidos(MethodArgumentNotValidException ex) {
        var campo = ex.getBindingResult().getFieldError();
        return Map.of("mensaje", campo == null ? "Revisa los datos enviados." : campo.getDefaultMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> datosInvalidos() {
        return Map.of("mensaje", "Revisa los datos enviados.");
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> inventarioOcupado() {
        return Map.of("mensaje", "El inventario está siendo actualizado. Inténtalo nuevamente.");
    }
}
