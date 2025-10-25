package urlshortener.unit.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import urlshortener.entity.UrlMapping;
import urlshortener.exceptions.ShortCodeGenerationException;
import urlshortener.exceptions.UrlNotFoundException;
import urlshortener.repository.PostgresUrlRepository;
import urlshortener.repository.RedisUrlRepository;
import urlshortener.service.UrlService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {

  @Mock
  private PostgresUrlRepository postgresUrlRepository;

  @Mock
  private RedisUrlRepository redisUrlRepository;

  private UrlService urlService;

  private final int maxAttempts = 10;
  private final int lenUrl = 6;

  @BeforeEach
  void setUp() {
    urlService = new UrlService(postgresUrlRepository, redisUrlRepository, maxAttempts);
  }

  @Test
  void shortenUrShouldGenerateShortCodeAndSaveWhenNoCollision() {
    String originalUrl = "https://example.com";
    when(postgresUrlRepository.existsByShortCode(anyString())).thenReturn(false);
    when(postgresUrlRepository.save(any(UrlMapping.class))).thenAnswer(invocation -> invocation.getArgument(0));

    String shortCode = urlService.shortenUrl(originalUrl, lenUrl);

    assertNotNull(shortCode);
    assertEquals(lenUrl, shortCode.length());
    verify(postgresUrlRepository).save(any(UrlMapping.class));
    verify(redisUrlRepository).cacheUrl(eq(shortCode), eq(originalUrl));
  }

  @Test
  void shortenUrlShouldRetryOnCollisionAndSucceed() {
    String originalUrl = "https://example.com";
    when(postgresUrlRepository.existsByShortCode(anyString()))
        .thenReturn(true)  // First collision
        .thenReturn(false);  // Second success
    when(postgresUrlRepository.save(any(UrlMapping.class))).thenAnswer(invocation -> invocation.getArgument(0));

    String shortCode = urlService.shortenUrl(originalUrl, lenUrl);

    assertNotNull(shortCode);
    verify(postgresUrlRepository, times(2)).existsByShortCode(anyString());
    verify(postgresUrlRepository).save(any(UrlMapping.class));
    verify(redisUrlRepository).cacheUrl(eq(shortCode), eq(originalUrl));
  }

  @Test
  void shortenUrlShouldThrowExceptionAfterMaxAttempts() {
    String originalUrl = "https://example.com";
    when(postgresUrlRepository.existsByShortCode(anyString())).thenReturn(true);  // Always collision

    assertThrows(ShortCodeGenerationException.class, () -> urlService.shortenUrl(originalUrl, lenUrl));
    verify(postgresUrlRepository, times(maxAttempts)).existsByShortCode(anyString());
    verify(postgresUrlRepository, never()).save(any());
  }

  @Test
  void shortenUrlShouldThrowStorageExceptionOnDataAccessError() {
    String originalUrl = "https://example.com";
    when(postgresUrlRepository.existsByShortCode(anyString())).thenThrow(new RuntimeException("DB error"));

    assertThrows(RuntimeException.class, () -> urlService.shortenUrl(originalUrl, lenUrl));
  }

  @Test
  void getOriginalUrlShouldReturnFromCacheWhenHit() {
    String shortCode = "abc123";
    String expectedUrl = "https://example.com";
    when(redisUrlRepository.findOriginalUrl(shortCode)).thenReturn(expectedUrl);

    String result = urlService.getOriginalUrl(shortCode);

    assertEquals(expectedUrl, result);
    verify(redisUrlRepository).findOriginalUrl(shortCode);
    verify(postgresUrlRepository, never()).findByShortCode(anyString());
  }

  @Test
  void getOriginalUrlShouldReturnFromPostgresWhenCacheMissAndCacheIt() {
    String shortCode = "abc123";
    String expectedUrl = "https://example.com";
    UrlMapping mapping = new UrlMapping();
    mapping.setShortCode(shortCode);
    mapping.setOriginalUrl(expectedUrl);

    when(redisUrlRepository.findOriginalUrl(shortCode)).thenReturn(null);
    when(postgresUrlRepository.findByShortCode(shortCode)).thenReturn(mapping);

    String result = urlService.getOriginalUrl(shortCode);

    assertEquals(expectedUrl, result);
    verify(redisUrlRepository).findOriginalUrl(shortCode);
    verify(postgresUrlRepository).findByShortCode(shortCode);
    verify(redisUrlRepository).cacheUrl(shortCode, expectedUrl);
  }

  @Test
  void getOriginalUrlShouldThrowNotFoundWhenMissing() {
    String shortCode = "nonexistent";
    when(redisUrlRepository.findOriginalUrl(shortCode)).thenReturn(null);
    when(postgresUrlRepository.findByShortCode(shortCode)).thenReturn(null);

    assertThrows(UrlNotFoundException.class, () -> urlService.getOriginalUrl(shortCode));
    verify(redisUrlRepository).findOriginalUrl(shortCode);
    verify(postgresUrlRepository).findByShortCode(shortCode);
    verify(redisUrlRepository, never()).cacheUrl(anyString(), anyString());
  }

  @Test
  void getOriginalUrlShouldThrowStorageExceptionOnDataAccessError() {
    String shortCode = "abc123";
    when(redisUrlRepository.findOriginalUrl(shortCode)).thenThrow(new RuntimeException("Redis error"));

    assertThrows(RuntimeException.class, () -> urlService.getOriginalUrl(shortCode));
  }
}
