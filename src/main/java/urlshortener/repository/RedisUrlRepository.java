package urlshortener.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

@Repository
public class RedisUrlRepository {
  private static final Logger log = LoggerFactory.getLogger(RedisUrlRepository.class);
  private final StringRedisTemplate redisTemplate;
  private final String prefix = "shorturl:";
  private final long ttlDays;

  public RedisUrlRepository(StringRedisTemplate redisTemplate, @Value("${app.cache-ttl-days:1}") long ttlDays) {
    this.redisTemplate = redisTemplate;
    this.ttlDays = ttlDays;
  }

  public String findOriginalUrl(String shortCode) {
    log.debug("Redis: find original url {}", shortCode);
    return redisTemplate.opsForValue().get(prefix + shortCode);
  }

  public void cacheUrl(String shortCode, String originalUrl) {
    log.debug("Redis: caching {} -> {}", shortCode, originalUrl);
    redisTemplate.opsForValue().set(prefix + shortCode, originalUrl, ttlDays, TimeUnit.DAYS);
  }
}