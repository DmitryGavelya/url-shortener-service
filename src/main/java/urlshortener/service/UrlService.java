package urlshortener.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import urlshortener.entity.UrlMapping;
import urlshortener.exceptions.ShortCodeGenerationException;
import urlshortener.exceptions.StorageException;
import urlshortener.exceptions.UrlBlacklistException;
import urlshortener.exceptions.UrlNotFoundException;
import urlshortener.repository.PostgresUrlRepository;
import urlshortener.repository.RedisUrlRepository;

import java.security.SecureRandom;
import java.util.Set;

@Service
public class UrlService {
  private static final Logger log = LoggerFactory.getLogger(UrlService.class);
  private final PostgresUrlRepository postgresUrlRepository;
  private final RedisUrlRepository redisUrlRepository;
  private static final String CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
  private final SecureRandom random = new SecureRandom();
  private final int maxAttempts;
  private static final Set<String> BLACKLISTED_DOMAINS = Set.of(
      "facebook.com", "www.facebook.com",
      "fb.com", "www.fb.com", "youtube.com"
  );

  public UrlService(PostgresUrlRepository postgresUrlRepository, RedisUrlRepository redisUrlRepository, @Value("${app.max-attempts:10}") int maxAttempts) {
    this.postgresUrlRepository = postgresUrlRepository;
    this.redisUrlRepository = redisUrlRepository;
    this.maxAttempts = maxAttempts;
  }

  @Transactional
  public String shortenUrl(String originalUrl, int lenUrl) {
    String normalized = normalizeUrl(originalUrl);
    log.info("Shorten originalUrl {} (normalized: {})", originalUrl, normalized);

    checkBlacklist(normalized);

    for (int attempt = 0; attempt < maxAttempts; attempt++) {
      String code = generateCode(lenUrl);
      try {
        if (!postgresUrlRepository.existsByShortCode(code)) {
          UrlMapping mapping = new UrlMapping();
          mapping.setShortCode(code);
          mapping.setOriginalUrl(normalized);
          postgresUrlRepository.save(mapping);
          redisUrlRepository.cacheUrl(code, normalized);
          return code;
        }
      } catch (DataAccessException e) {
        log.error("Failed to save in Postgres: {}", code, e);
        throw new StorageException("Failed to access storage", e);
      }
    }
    throw new ShortCodeGenerationException("Failed short code");
  }

  private String normalizeUrl(String url) {
    if (url == null || url.isBlank()) return url;
    String trimmed = url.trim();
    if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
      return "https://" + trimmed;
    }
    return trimmed;
  }

  private void checkBlacklist(String url) {
    try {
      java.net.URI uri = new java.net.URI(url);
      String host = uri.getHost();
      if (host != null && BLACKLISTED_DOMAINS.contains(host.toLowerCase())) {
        throw new UrlBlacklistException("URL from domain '" + host + "' is not allowed");
      }
    } catch (java.net.URISyntaxException e) {
      // невалидный URL — пропускаем, пусть дальше упадёт само
    }
  }

  public String getOriginalUrl(String shortCode) {
    try {
      // Сначала проверка в Redis cache
      String cachedUrl = redisUrlRepository.findOriginalUrl(shortCode);
      if (cachedUrl != null) {
        log.debug("find in redis cache url: {}", cachedUrl);
        return cachedUrl;
      }
      // Просто PostgreSQL
      log.debug("Use postgreSQL for shortCode {}", shortCode);
      UrlMapping mapping = postgresUrlRepository.findByShortCode(shortCode);
      if (mapping == null) {
        throw new UrlNotFoundException("original url not found for code: " + shortCode);
      }

      redisUrlRepository.cacheUrl(shortCode, mapping.getOriginalUrl());
      log.debug("Cache doesn't exist for code: {}", shortCode);
      return mapping.getOriginalUrl();
    } catch (DataAccessException e) {
      log.error("Storage error for code: {}", shortCode, e);
      throw new StorageException("Failed to access storage", e);
    }
  }

  private String generateCode(int length) {
    StringBuilder sb = new StringBuilder(length);
    for (int i = 0; i < length; i++) {
      sb.append(CHARS.charAt(random.nextInt(CHARS.length())));
    }
    return sb.toString();
  }
}
