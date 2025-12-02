package com.userservice.config;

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

    @Value("${app.openapi.prod-url:https://api.userservice.com}")
    private String prodUrl;

    @Bean
    public OpenAPI userServiceOpenAPI() {
        Server devServer = new Server()
                .url(devUrl)
                .description("Сервер для разработки");

        Server prodServer = new Server()
                .url(prodUrl)
                .description("Сервер для продакшена");

        Contact contact = new Contact()
                .email("support@userservice.com")
                .name("User Service Team")
                .url("https://userservice.com");

        License mitLicense = new License()
                .name("MIT License")
                .url("https://choosealicense.com/licenses/mit/");

        Info info = new Info()
                .title("User Service API")
                .version("1.0.0")
                .contact(contact)
                .description("""
                        ## API для управления пользователями
                        
                        Этот API предоставляет CRUD операции для управления пользователями:
                        - Создание новых пользователей
                        - Получение информации о пользователях
                        - Обновление данных пользователей
                        - Удаление пользователей
                        
                        ### Особенности:
                        - Валидация входных данных
                        - Поддержка HATEOAS (гипермедиа)
                        - Пагинация и сортировка
                        - Поиск по email
                        """);
        return new OpenAPI()
                .info(info)
                .servers(List.of(devServer, prodServer));
    }
}