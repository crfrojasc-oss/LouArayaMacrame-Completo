package cl.triskeledu.notificaciones.exception;

import feign.FeignException;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ManejadorExcepcionesApi {
    @ExceptionHandler(ExcepcionApi.class)
    public ResponseEntity<Map<String, Object>> handleApi(ExcepcionApi exception) {
        return ResponseEntity.status(exception.getStatus()).body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, Object>> handleFeign(FeignException exception) {
        HttpStatus remoteStatus = HttpStatus.resolve(exception.status());
        HttpStatus status = remoteStatus == null || remoteStatus.is5xxServerError()
                ? HttpStatus.SERVICE_UNAVAILABLE
                : remoteStatus.is4xxClientError() ? remoteStatus : HttpStatus.BAD_GATEWAY;
        String message = status == HttpStatus.NOT_FOUND
                ? "El usuario solicitado no existe en el servicio de usuarios."
                : status == HttpStatus.SERVICE_UNAVAILABLE
                        ? "El servicio de usuarios no está disponible."
                        : "El servicio de usuarios rechazó la operación.";
        return ResponseEntity.status(status).body(Map.of("message", message));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new TreeMap<>();
        for (FieldError error : exception.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return ResponseEntity.badRequest().body(Map.of("message", "Hay errores de validación", "errors", errors));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConflict(DataIntegrityViolationException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "La notificación no pudo guardarse por un conflicto de datos."));
    }
}
