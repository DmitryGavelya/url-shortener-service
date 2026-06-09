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
      String shortCode = urlService.shortenUrl(shortenRequest.originalUrl(), shortenRequest.lenUrl());
      log.info("URL shortened - code: {}", shortCode);
      return ResponseEntity.ok(new ShortenResponse(shortCode));
  }

  @Override
  public ResponseEntity<?> redirect(String shortCode) {
    log.info("Redirect request with code: {}", shortCode);
      String originalUrl = urlService.getOriginalUrl(shortCode);
      log.info("Retrieved URL from service: {}", originalUrl);
      return ResponseEntity.status(HttpStatus.FOUND).header("Location", originalUrl).build();
  }
}
