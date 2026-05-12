package com.awscertmanager.shared.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AWS Cert Manager API")
                        .description("API REST para Sistema de Gestão de Certificações AWS — Monólito Modular DDD")
                        .version("0.1.0")
                        .contact(new Contact()
                                .name("AWS Cert Manager Team")
                                .email("admin@awscertmanager.com"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")));
    }
}
