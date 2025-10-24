package urlshortener.dto;

public class ShortenResponse {
  private final String shortCode;

  public ShortenResponse(String shortCode) {
    this.shortCode = shortCode;
  }

  public String getShortCode() {
    return shortCode;
  }
}
