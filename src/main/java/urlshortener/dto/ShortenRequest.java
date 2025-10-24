package urlshortener.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ShortenRequest(
    @Schema(description = "Original long URL to shorten",
        example = "https://example.com/very-long-path")
    @NotBlank(message = "URL cannot be empty")
    // обычный @URL пропускает https:// и url без точек
    @Pattern(regexp = "^(https?)://[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}(/.*)?$",
        message = "Invalid URL format")
    String originalUrl,

    @Min(value = 4, message = "Length must be at least 4")
    @Max(value = 10, message = "Length must not exceed 10")
    int lenUrl
) {}
