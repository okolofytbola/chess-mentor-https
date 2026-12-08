package com.example.demo.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Chess Platform API",
                description = "REST API шахматной образовательной платформы. " +
                        "Управление пользователями, уроками, упражнениями, позициями и ходами. " +
                        "Для доступа к защищённым эндпоинтам необходимо пройти авторизацию через /api/auth/login " +
                        "и передать полученный JWT-токен в заголовке Authorization: Bearer {token}.",
                version = "1.0.0",
                contact = @Contact(
                        name = "Chess Platform Team",
                        email = "admin@chess-platform.ru"
                )
        )
)
@SecurityScheme(
        name = "bearerAuth",
        description = "JWT авторизация. Получите токен через POST /api/auth/login и введите: Bearer {token}",
        scheme = "bearer",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
}
