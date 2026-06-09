package urlshortener.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import urlshortener.dto.ShortenRequest;
import urlshortener.dto.ShortenResponse;
import urlshortener.exceptions.ShortCodeGenerationException;
import urlshortener.exceptions.StorageException;
import urlshortener.exceptions.UrlBlacklistException;
import urlshortener.exceptions.UrlNotFoundException;
import urlshortener.service.UrlService;

import java.util.Map;

@RestController
@RequestMapping("/")
public class UrlController implements UrlOperations {
  private final UrlService urlService;
  private static final Logger log = LoggerFactory.getLogger(UrlController.class);

  public UrlController(UrlService urlService) {
    this.urlService = urlService;
  }

  @Override
  public ResponseEntity<?> shorten(ShortenRequest shortenRequest) {
    log.info("Shorten request - url: {}, length: {}", shortenRequest.originalUrl(), shortenRequest.lenUrl());
    try {
      String shortCode = urlService.shortenUrl(shortenRequest.originalUrl(), shortenRequest.lenUrl());
      log.info("URL shortened - code: {}", shortCode);
      return ResponseEntity.ok(new ShortenResponse(shortCode));
    } catch (UrlBlacklistException e) {                          // ← добавить
      log.warn("Blacklisted URL '{}': {}", shortenRequest.originalUrl(), e.getMessage());
      return ResponseEntity.status(HttpStatus.FORBIDDEN)
          .body(Map.of("error", e.getMessage()));
    } catch (ShortCodeGenerationException e) {
      log.warn("Failed to generate unique short code for URL '{}': {}",
          shortenRequest.originalUrl(), e.getMessage());
      return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
          .body(Map.of("error", "Could not generate unique short code"));
    } catch (StorageException e) {
      log.error("Storage error with URL '{}': {}",
          shortenRequest.originalUrl(), e.getMessage(), e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("error", "Service temporarily unavailable, please try again later"));
    }
  }

  @Override
  public ResponseEntity<?> redirect(String shortCode) {
    log.info("Redirect request with code: {}", shortCode);
    try {
      String originalUrl = urlService.getOriginalUrl(shortCode);
      log.info("Retrieved URL from service: {}", originalUrl);
      return ResponseEntity.status(HttpStatus.FOUND).header("Location", originalUrl).build();
    } catch (UrlNotFoundException e) {
      log.warn("Short code not found: '{}'", shortCode);
      return ResponseEntity.notFound().build();
    } catch (StorageException e) {
      // ошибка БД
      log.error("Storage error during redirect for code '{}': {}", shortCode, e.getMessage(), e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Service temporarily unavailable, please try again later"));
    }
  }
}
