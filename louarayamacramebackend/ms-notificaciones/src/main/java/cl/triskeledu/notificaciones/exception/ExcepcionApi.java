package cl.triskeledu.notificaciones.exception;

import org.springframework.http.HttpStatus;

public class ExcepcionApi extends RuntimeException {
    private final HttpStatus status;

    public ExcepcionApi(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
