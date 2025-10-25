package urlshortener.integration.repositories;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import urlshortener.entity.UrlMapping;
import urlshortener.repository.PostgresUrlRepository;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class PostgresUrlRepositoryTest {

  @Container
  public static final PostgreSQLContainer<?> POSTGRES =
      new PostgreSQLContainer<>("postgres:16")
          .withDatabaseName("testdb")
          .withUsername("test")
          .withPassword("test");

  @DynamicPropertySource
  static void setProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
    registry.add("spring.datasource.username", POSTGRES::getUsername);
    registry.add("spring.datasource.password", POSTGRES::getPassword);
    registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
  }

  @Autowired
  private TestEntityManager entityManager;

  @Autowired
  private PostgresUrlRepository postgresUrlRepository;

  @BeforeEach
  void setUp() {
    entityManager.getEntityManager().createQuery("DELETE FROM UrlMapping").executeUpdate();
  }


  private static final String shortCode = "test123";
  private static final  String originalUrl = "https://test.com";

  @Test
  public void findByShortCode_shouldReturnMappingWhenExists() {
    UrlMapping mapping = new UrlMapping();
    mapping.setShortCode(shortCode);
    mapping.setOriginalUrl(originalUrl);
    entityManager.persistAndFlush(mapping);

    UrlMapping result = postgresUrlRepository.findByShortCode(shortCode);

    assertNotNull(result);
    assertEquals(shortCode, result.getShortCode());
    assertEquals(originalUrl, result.getOriginalUrl());
  }

  @Test
  public void findByShortCode_shouldReturnNullWhenNotExists() {
    UrlMapping result = postgresUrlRepository.findByShortCode("not_exist");

    assertNull(result);
  }

  @Test
  public void existsByShortCode_shouldReturnTrueWhenExists() {
    UrlMapping mapping = new UrlMapping();
    mapping.setShortCode(shortCode);
    mapping.setOriginalUrl(originalUrl);
    entityManager.persistAndFlush(mapping);

    boolean exists = postgresUrlRepository.existsByShortCode(shortCode);
    assertTrue(exists);
  }

  @Test
  public void existsByShortCode_shouldReturnFalseWhenNotExists() {
    boolean exists = postgresUrlRepository.existsByShortCode("not_exist");
    assertFalse(exists);
  }

  @Test
  public void save_shouldPersistNewMapping() {
    UrlMapping mapping = new UrlMapping();
    mapping.setShortCode(shortCode);
    mapping.setOriginalUrl(originalUrl);
    postgresUrlRepository.save(mapping);

    UrlMapping saved = postgresUrlRepository.findByShortCode(shortCode);
    assertNotNull(saved);
    assertEquals(shortCode, saved.getShortCode());
    assertEquals(originalUrl, saved.getOriginalUrl());
  }
}
