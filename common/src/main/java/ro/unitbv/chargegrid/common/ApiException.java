package ro.unitbv.chargegrid.common;

import org.springframework.http.HttpStatus;

/** Eroare de business; GlobalExceptionHandler o transformă în răspuns HTTP cu codul dat. */
public class ApiException extends RuntimeException {
    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public static ApiException notFound(String what) {
        return new ApiException(HttpStatus.NOT_FOUND, what + " nu există");
    }

    public HttpStatus getStatus() {
        return status;
    }
}
