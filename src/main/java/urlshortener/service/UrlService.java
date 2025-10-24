package urlshortener.service;


import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import urlshortener.exceptions.ShortCodeGenerationException;
import urlshortener.exceptions.StorageException;
import urlshortener.exceptions.UrlNotFoundException;
import urlshortener.repository.UrlRepository;
import java.security.SecureRandom;

@Service
public class UrlService {
  private final UrlRepository urlRepository;
  private static final String CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
  private final SecureRandom random = new SecureRandom();
  private final int MAX_ATTEMPTS = 10;
  private static final Logger log = LoggerFactory.getLogger(UrlService.class);


  public UrlService(UrlRepository urlRepository) {
    this.urlRepository = urlRepository;
  }

  public String shortenUrl(String originalUrl, int lenUrl) {
    for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
      String code = generateCode(lenUrl);
      try {
        // Чтобы сделать операцию потокобезопасно (атомарную)
        if (urlRepository.saveIfAbsent(code, originalUrl)) {
          return code;
        }
      } catch (DataAccessException e) {
        log.error("Failed to check existence: {}", code, e);
        throw new StorageException("Failed to access storage", e);
      }
    }
    throw new ShortCodeGenerationException(
        "Failed to generate unique short code after " + MAX_ATTEMPTS + " attempts (length: " + lenUrl + ")");
  }

  public String getOriginalUrl(String shortCode) {
    try {
      String originalUrl = urlRepository.findOriginalUrl(shortCode);
      if (originalUrl == null) throw new UrlNotFoundException("original url not found");
      return originalUrl;
    } catch (DataAccessException e) {
      log.error("Storage error URL for code: {}", shortCode, e);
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
