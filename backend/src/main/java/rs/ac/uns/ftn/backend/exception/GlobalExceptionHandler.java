package rs.ac.uns.ftn.backend.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Comparator;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Map<String, Integer> FIELD_ORDER = Map.of(
            "username", 0,
            "password", 1,
            "firstName", 2,
            "lastName", 3,
            "email", 4
    );

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .min(Comparator.comparing(fieldError -> FIELD_ORDER.getOrDefault(fieldError.getField(), Integer.MAX_VALUE)))
                .map(FieldError::getDefaultMessage)
                .orElse("Neispravni podaci.");
        return ResponseEntity.badRequest().body(message);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        String rootMessage = e.getMostSpecificCause().getMessage();
        return ResponseEntity.badRequest().body("Greška u bazi podataka: " + rootMessage);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }
}