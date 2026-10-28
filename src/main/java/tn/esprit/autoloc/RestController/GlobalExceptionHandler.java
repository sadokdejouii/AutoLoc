package tn.esprit.autoloc.RestController;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tn.esprit.autoloc.Exception.ResourceNotFoundException;
import java.time.ZoneId;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(
            ResourceNotFoundException ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                Map.of(
                        "statut", 404,
                        "message", ex.getMessage(),
                        "horodatage", LocalDateTime.now(ZoneId.of("Africa/Tunis")).toString()
                )
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(
            IllegalArgumentException ex) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                Map.of(
                        "statut", 400,
                        "message", ex.getMessage(),
                        "horodatage", LocalDateTime.now(ZoneId.of("Africa/Tunis")).toString()
                )
        );
    }
}
