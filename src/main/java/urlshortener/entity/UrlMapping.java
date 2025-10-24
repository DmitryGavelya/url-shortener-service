package urlshortener.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "url_mappings")
public class UrlMapping {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true, nullable = false)
  private String shortCode;

  @Column(nullable = false)
  private String originalUrl;

  @Column(nullable = false)
  private LocalDateTime createdAt = LocalDateTime.now();

  public UrlMapping() {}

  public Long getId() {
    return id;
  }

  public String getShortCode() {
    return shortCode;
  }

  public void setShortCode(String shortCode) {
    this.shortCode = shortCode;
  }

  public String getOriginalUrl() {
    return originalUrl;
  }

  public void setOriginalUrl(String originalUrl) {
    this.originalUrl = originalUrl;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

}