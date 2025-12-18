package com.empresa.servicio.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de OpenAPI/Swagger para el microservicio.
 *
 * Instrucciones:
 * 1. Agregar dependencia springdoc-openapi en pom.xml
 * 2. Copiar esta clase al paquete config del proyecto
 * 3. Ajustar valores según el servicio
 *
 * Dependencia Maven:
 * <dependency>
 *     <groupId>org.springdoc</groupId>
 *     <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
 *     <version>2.3.0</version>
 * </dependency>
 */
@Configuration
public class OpenApiConfig {

    @Value("${spring.application.name:Microservicio}")
    private String applicationName;

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearer-jwt";

        return new OpenAPI()
            // Información del API
            .info(new Info()
                .title(applicationName + " API")
                .version("1.0.0")
                .description("""
                    API REST del microservicio.

                    ## Estructura de Respuestas
                    Todas las respuestas usan `ApiResponseEnvelope`:
                    - `data`: Payload de datos (null en error)
                    - `meta`: Metadatos (versión, correlationId)
                    - `error`: Detalles del error (null en éxito)

                    ## Trazabilidad
                    Incluir header `X-Correlation-Id` en todas las peticiones.
                    """)
                .contact(new Contact()
                    .name("Equipo de Desarrollo")
                    .email("desarrollo@empresa.com")
                    .url("https://empresa.com"))
                .license(new License()
                    .name("Propietario")
                    .url("https://empresa.com/licenses")))

            // Servidores
            .servers(List.of(
                new Server()
                    .url("http://localhost:" + serverPort)
                    .description("Desarrollo"),
                new Server()
                    .url("https://api.empresa.com")
                    .description("Producción")))

            // Seguridad JWT
            .addSecurityItem(new SecurityRequirement()
                .addList(securitySchemeName))
            .components(new Components()
                .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                    .name(securitySchemeName)
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("Token JWT obtenido del endpoint /api/v1/auth/login")));
    }
}
