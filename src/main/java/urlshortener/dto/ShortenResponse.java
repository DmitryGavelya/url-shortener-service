package urlshortener.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public class ShortenResponse {
  @Schema(
      description = "Generated short code",
      example = "qwerty123",
      minLength = 5,
      maxLength = 10
  )
  private final String shortCode;

  public ShortenResponse(String shortCode) {
    this.shortCode = shortCode;
  }

  public String getShortCode() {
    return shortCode;
  }
}
