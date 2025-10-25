package urlshortener.unit.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import urlshortener.controller.UrlController;
import urlshortener.exceptions.UrlNotFoundException;
import urlshortener.service.UrlService;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UrlControllerTest {

  private MockMvc mockMvc;
  private UrlService urlService = mock(UrlService.class);

  @BeforeEach
  void setUp() {
    UrlController controller = new UrlController(urlService);
    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  void shouldReturnOkWhenShorteningValidUrl() throws Exception {
    mockMvc.perform(post("/api/urls/shorten")
            .contentType("application/json")
            .content("""
                    {"originalUrl": "https://example.com", "lenUrl": 6}
                    """))
        .andExpect(status().isOk());
  }

  @Test
  void shouldReturnOkWhenShorteningNotValidUrl() throws Exception {
    mockMvc.perform(post("/api/urls/shorten")
            .contentType("application/json")
            .content("""
                    {"originalUrl": "https:/example.com", "lenUrl": 6}
                    """))
        .andExpect(status().is4xxClientError());
  }

  @Test
  void shouldReturnOkWhenShorteningNotValidLength() throws Exception {
    mockMvc.perform(post("/api/urls/shorten")
            .contentType("application/json")
            .content("""
                    {"originalUrl": "https:/example.com", "lenUrl": 4}
                    """))
        .andExpect(status().is4xxClientError());
  }

  @Test
  void shouldShortenUrlAndThenRedirectToOriginal() throws Exception {
    Map<String, String> storage = new HashMap<>();

    when(urlService.shortenUrl("https://example.com", 5))
        .thenAnswer(invocation -> {
          String url = invocation.getArgument(0);
          String shortCode = "abcd";
          storage.put(shortCode, url);
          return shortCode;
        });

    when(urlService.getOriginalUrl(anyString()))
        .thenAnswer(invocation -> {
          String code = invocation.getArgument(0);
          String url = storage.get(code);
          if (url == null) {
            throw new UrlNotFoundException("Not found");
          }
          return url;
        });

    mockMvc.perform(post("/api/urls/shorten")
            .contentType(APPLICATION_JSON)
            .content("""
                {"originalUrl": "https://example.com", "lenUrl": 5}
                """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.shortCode").value("abcd"))
        .andReturn();

    mockMvc.perform(get("/api/urls/abcd"))
        .andExpect(status().isFound())
        .andExpect(header().string("Location", "https://example.com"));
  }
}