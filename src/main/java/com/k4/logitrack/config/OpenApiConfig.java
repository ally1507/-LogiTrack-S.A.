package com.k4.logitrack.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 3: http://localhost:8080/swagger-ui.html
 * Boton "Authorize": pegar el token que devuelve /auth/login (sin la palabra Bearer).
 */
@Configuration
public class OpenApiConfig {

    //Titulo, descripcion y boton para poner el token en Swagger
    @Bean
    public OpenAPI customOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("LogiTrack S.A. - Gestion y auditoria de bodegas")
                        .version("1.0")
                        .description("""
                                API REST para controlar bodegas, productos, inventario por sede,
                                movimientos (entradas, salidas y transferencias) y la auditoria
                                automatica de cada cambio.

                                Usuarios de prueba (contrasena 1234): admin (ADMIN), asesor (ASESOR),
                                jperez / mgomez / lrodriguez (EMPLEADO).""")
                        .contact(new Contact().name("LogiTrack S.A.")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
