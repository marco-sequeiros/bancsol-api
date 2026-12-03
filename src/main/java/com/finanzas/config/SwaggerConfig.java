package com.finanzas.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI finanzasOpenApi() {
        return new OpenAPI().info(new Info().title("BancoSol - Sistema de Gestión Financiera Personal")
                .version("1.0.0")
                .description("API REST de ingresos en BOB y USD. Sin login. Primero cree un usuario y use su userId."));
    }
}
