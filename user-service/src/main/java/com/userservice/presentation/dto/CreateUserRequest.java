package com.userservice.presentation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "DTO для создания нового пользователя")
public class CreateUserRequest {

    @NotBlank(message = "Email обязателен")
    @Email(message = "Некорректный формат email")
    @Schema(description = "Email пользователя", example = "user@example.com", required = true)
    private String email;

    @NotBlank(message = "Имя пользователя обязательно")
    @Size(min = 2, max = 50, message = "Имя пользователя должно быть от 2 до 50 символов")
    @Schema(description = "Имя пользователя", example = "Иван Иванов", required = true)
    private String username;

    @Size(max = 10, message = "Язык не должен превышать 10 символов")
    @Schema(description = "Язык пользователя", example = "ru")
    private String language;

    @Schema(description = "Статус пользователя", example = "ACTIVE")
    private String status;
}