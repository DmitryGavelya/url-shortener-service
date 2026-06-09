package urlshortener.exceptions;

public class UrlBlacklistException extends RuntimeException {
  public UrlBlacklistException(String message) {
    super(message);
  }
}