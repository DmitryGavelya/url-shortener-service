package urlshortener.repository;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UrlRepository {
  private final StringRedisTemplate redisTemplate;
  private final String prefix = "shorturl:";
  private static final Logger log = LoggerFactory.getLogger(UrlRepository.class);

  public UrlRepository(StringRedisTemplate redisTemplate) {
    this.redisTemplate = redisTemplate;
  }

  public String findOriginalUrl(String shortCode) {
    log.debug("find original url {}", shortCode);
    return redisTemplate.opsForValue().get(prefix + shortCode);
  }

  public boolean saveIfAbsent(String shortCode, String originalUrl) {
    log.debug("Attempt to save if absent: {} -> {}", prefix + shortCode, originalUrl);
    return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(prefix + shortCode, originalUrl));
  }
}
