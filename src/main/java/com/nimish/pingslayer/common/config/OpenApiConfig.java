package com.nimish.pingslayer.common.config;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

  @Bean
  public OpenAPI pingSlayerOpenAPI() {
    return new OpenAPI()
        .info(new Info()
                  .title("PingSlayer API")
                  .description("Endpoint monitoring, uptime availability, and time-series latency analytics")
                  .version("v1.0"));
  }
}