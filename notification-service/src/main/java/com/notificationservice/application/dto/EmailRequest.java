package com.notificationservice.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Запрос на отправку email")
public class EmailRequest {

    @Schema(
            description = "Email адрес получателя",
            required = true,
            example = "user@example.com"
    )
    @NotBlank
    @Email
    private String to;

    @Schema(
            description = "Тема письма",
            required = true,
            example = "Добро пожаловать в наш сервис!"
    )
    @NotBlank
    private String subject;

    @Schema(
            description = "Текст сообщения",
            required = true,
            example = "Уважаемый пользователь, добро пожаловать в наш сервис!"
    )
    @NotBlank
    private String message;
}