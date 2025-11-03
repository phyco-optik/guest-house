package com.guesthouse.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * This configuration customizes the Swagger UI (OpenAPI 3).
 * It will automatically document all your REST endpoints.
 * Access it at: http://localhost:8080/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI vipRideOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Guest House Backend API")
                        .version("1.0.0")
                        .description("REST API documentation for the Guest House App"));
    }
}
