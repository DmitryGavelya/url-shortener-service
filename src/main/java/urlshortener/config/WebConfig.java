package urlshortener.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

  @Value("${web.cors.allowed-origins}")
  private String[] allowedOrigins;

  @Value("${web.cors.allowed-methods}")
  private String[] allowedMethods;

  @Override
  public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/**")  // Для всех endpoints
        .allowedOrigins(allowedOrigins)  // Читает из yml
        .allowedMethods(allowedMethods)
        .allowedHeaders("*")  // Или укажите нужные
        .allowCredentials(true)  // Если нужны cookies
        .maxAge(3600);  // Cache preflight
  }
}
