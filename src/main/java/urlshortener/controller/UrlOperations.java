package urlshortener.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import urlshortener.dto.ShortenRequest;

@RequestMapping("api/urls")
@Tag(name = "Url shortener API", description = "API for shortening and redirecting URLs ")
public interface UrlOperations {

  @Operation(summary = "Get short url by long url")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "create short url"),
    @ApiResponse(responseCode = "400", description = "Requested short code length is not available. All possible codes of this length are already in use"),
    @ApiResponse(responseCode = "500", description = "INTERNAL SERVER ERROR")
  })
  @PostMapping("/shorten")
  ResponseEntity<?> shorten(
      @Valid
      @RequestBody
      ShortenRequest shortenRequest
  );


  @Operation(summary = "Redirect to original url ")
  @ApiResponses({
      @ApiResponse(responseCode = "302", description = "Successful redirect"),
      @ApiResponse(responseCode = "404", description = "Short code not found"),
      @ApiResponse(responseCode = "500", description = "INTERNAL SERVER ERROR")
  })
  @GetMapping("/{shortCode}")
  ResponseEntity<?> redirect(@PathVariable String shortCode);
}
