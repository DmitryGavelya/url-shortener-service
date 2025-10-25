package urlshortener.integration.repositories;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import urlshortener.repository.RedisUrlRepository;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class RedisUrlRepositoryTest {

  @Container
  public static final GenericContainer<?> REDIS =
      new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
          .withExposedPorts(6379);

  @BeforeEach
  void setUp() {
    RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
    config.setHostName(REDIS.getHost());
    config.setPort(REDIS.getMappedPort(6379));

    LettuceConnectionFactory connectionFactory = new LettuceConnectionFactory(config);
    connectionFactory.afterPropertiesSet();

    StringRedisTemplate redisTemplate = new StringRedisTemplate(connectionFactory);
    redisTemplate.afterPropertiesSet();

    redisUrlRepository = new RedisUrlRepository(redisTemplate, 1L);

    redisTemplate.getConnectionFactory().getConnection().flushAll();
  }


  private RedisUrlRepository redisUrlRepository;

  private static final String shortCode = "qwerty";
  private static final String originalUrl = "https://qwerty.com";

  @Test
  public void findByShortCode_shouldReturnMappingWhenExists() {
    redisUrlRepository.cacheUrl(shortCode, originalUrl);

    assertEquals(originalUrl, redisUrlRepository.findOriginalUrl(shortCode));
  }

  @Test
  public void findByShortCode_shouldReturnNullWhenNotExist() {
    assertNull(redisUrlRepository.findOriginalUrl(shortCode));
  }

  @Test
  public void findByShortCode_shouldReturnShortCode() {
    redisUrlRepository.cacheUrl(shortCode, originalUrl);
    assertEquals(originalUrl, redisUrlRepository.findOriginalUrl(shortCode));
    assertThrows(IllegalArgumentException.class, () -> redisUrlRepository.cacheUrl("123" + shortCode, null));
  }
}
