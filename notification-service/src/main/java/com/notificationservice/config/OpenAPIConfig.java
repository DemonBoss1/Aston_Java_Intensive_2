package com.notificationservice.config;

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

@Configuration
public class OpenAPIConfig {

    @Value("${app.openapi.dev-url:http://localhost:8080}")
    private String devUrl;

    @Value("${app.openapi.prod-url:https://api.notificationservice.com}")
    private String prodUrl;

    @Bean
    public OpenAPI notificationServiceOpenAPI() {
        Server devServer = new Server()
                .url(devUrl)
                .description("Сервер для разработки");

        Server prodServer = new Server()
                .url(prodUrl)
                .description("Сервер для продакшена");

        Contact contact = new Contact()
                .email("support@notificationservice.com")
                .name("Notification Service Team")
                .url("https://notificationservice.com");

        License mitLicense = new License()
                .name("MIT License")
                .url("https://choosealicense.com/licenses/mit/");

        Info info = new Info()
                .title("Notification Service API")
                .version("1.0.0")
                .contact(contact)
                .description("""
                        ## API для управления email уведомлениями
                        
                        Этот API предоставляет операции для отправки email уведомлений:
                        - Обработка событий пользователей (создание/удаление)
                        - Отправка произвольных email сообщений
                        - Отправка стандартных приветственных писем
                        - Отправка уведомлений об удалении аккаунта
                        - Поддержка нескольких языков (en, ru, es)
                        
                        ### Особенности:
                        - Многоязычная поддержка
                        - Поддержка HATEOAS (гипермедиа)
                        - Ретрей логика при ошибках отправки
                        - Логирование всех операций
                        """)
                .license(mitLicense);

        // Конфигурация безопасности (если используется JWT)
        SecurityScheme securityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .in(SecurityScheme.In.HEADER)
                .name("Authorization");

        SecurityRequirement securityRequirement = new SecurityRequirement()
                .addList("Bearer Authentication");

        return new OpenAPI()
                .info(info)
                .servers(List.of(devServer, prodServer))
                .components(new Components().addSecuritySchemes("Bearer Authentication", securityScheme))
                .addSecurityItem(securityRequirement);
    }
}