package org.example.internshiptrainingplacement.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Internship Training Placement API")
                        .version("1.0.0")
                        .description("Skill Progress Tracking & Placement Readiness Platform")
                        .contact(new Contact()
                                .name("ITP Team")
                                .url("https://example.com")));
    }
}
