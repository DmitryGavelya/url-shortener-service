package urlshortener.E2E;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import javax.sql.DataSource;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class E2eTest {

  @Container
  public static final GenericContainer<?> REDIS =
      new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
          .withExposedPorts(6379);

  @Container
  public static final PostgreSQLContainer<?> POSTGRES =
      new PostgreSQLContainer<>("postgres:16")
          .withDatabaseName("testdb")
          .withUsername("test")
          .withPassword("test");

  @DynamicPropertySource
  static void setProperties(DynamicPropertyRegistry registry) {
    // PostgreSQL
    registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
    registry.add("spring.datasource.username", POSTGRES::getUsername);
    registry.add("spring.datasource.password", POSTGRES::getPassword);
    registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");

    // Redis
    registry.add("spring.data.redis.host", REDIS::getHost);
    registry.add("spring.data.redis.port", () -> REDIS.getMappedPort(6379));
    registry.add("app.cache-ttl-days", () -> "1");

    registry.add("spring.flyway.enabled", () -> "true");
  }


  @Autowired
  private TestRestTemplate restTemplate;

  @Autowired
  private DataSource dataSource;

  @BeforeEach
  void setUp() {
    JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
    jdbcTemplate.execute("DELETE FROM url_mappings");
  }

  @Test
  void fullE2eShouldCreateShortUrlAndRedirect() {
    //step 1 create short URL
    String originalUrl = "https://habr.com";
    int lenUrl = 5;

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);

    String requestBody = "{\"originalUrl\":\"" + originalUrl + "\",\"lenUrl\":" + lenUrl + "}";
    HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

    ResponseEntity<Map> createResponse = restTemplate.postForEntity(
        "/api/urls/shorten", request, Map.class
    );

    assertEquals(HttpStatus.OK, createResponse.getStatusCode());
    assertNotNull(createResponse.getBody());

    String shortCode = (String) createResponse.getBody().get("shortCode");
    assertNotNull(shortCode);
    assertFalse(shortCode.isEmpty());

    // step 2 redirect
    ResponseEntity<Void> redirectResponse = restTemplate.getForEntity(
        "/api/urls/" + shortCode, Void.class
    );

    assertEquals(HttpStatus.OK, redirectResponse.getStatusCode());

    // step 3 check
    ResponseEntity<Map> secondCreateResponse = restTemplate.postForEntity(
        "/api/urls/shorten", request, Map.class
    );

    assertEquals(HttpStatus.OK, secondCreateResponse.getStatusCode());
    String sameShortCode = (String) secondCreateResponse.getBody().get("shortCode");
    assertNotEquals(shortCode, sameShortCode);
  }
}
