package urlshortener.exceptions;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, Object>> handleValidationErrors(MethodArgumentNotValidException ex) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("timestamp", LocalDateTime.now());
    body.put("status", HttpStatus.BAD_REQUEST.value());
    body.put("error", "Validation Failed");

    String details = ex.getBindingResult()
        .getFieldErrors()
        .stream()
        .map(error -> error.getField() + ": " + error.getDefaultMessage())
        .collect(Collectors.joining(", "));

    body.put("message", details);

    return ResponseEntity.badRequest().body(body);
  }

  @ExceptionHandler(ShortCodeGenerationException.class)
  public ResponseEntity<Map<String, String>> handleShortCodeGeneration(ShortCodeGenerationException ex) {
    log.warn("Short code generation failed: {}", ex.getMessage());
    return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
        .body(Map.of("error", "Could not generate unique short code"));
  }

  // Ошибка хранилища (500)
  @ExceptionHandler(StorageException.class)
  public ResponseEntity<Map<String, String>> handleStorage(StorageException ex) {
    log.error("Storage error", ex); // полный стек — для логов
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(Map.of("error", "Service temporarily unavailable, please try again later"));
  }

  // Ссылка не найдена (404)
  @ExceptionHandler(UrlNotFoundException.class)
  public ResponseEntity<Void> handleUrlNotFound(UrlNotFoundException ex) {
    log.warn("URL not found: {}", ex.getMessage());
    return ResponseEntity.notFound().build();
  }
}
