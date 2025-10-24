package urlshortener.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import urlshortener.entity.UrlMapping;

@Repository
public interface PostgresUrlRepository extends JpaRepository<UrlMapping, Long> {
  UrlMapping findByShortCode(String shortCode);
  boolean existsByShortCode(String shortCode);
}
