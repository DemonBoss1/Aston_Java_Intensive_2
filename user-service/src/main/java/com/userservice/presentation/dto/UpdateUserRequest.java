package com.userservice.presentation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "DTO для обновления пользователя")
public class UpdateUserRequest {

    @NotNull(message = "ID пользователя обязателен")
    @Schema(description = "ID пользователя", example = "1", required = true)
    private Long id;

    @Email(message = "Некорректный формат email")
    @Schema(description = "Email пользователя", example = "user@example.com")
    private String email;

    @Size(min = 2, max = 50, message = "Имя пользователя должно быть от 2 до 50 символов")
    @Schema(description = "Имя пользователя", example = "Иван Иванов")
    private String username;

    @Size(max = 10, message = "Язык не должен превышать 10 символов")
    @Schema(description = "Язык пользователя", example = "ru")
    private String language;

    @Schema(description = "Статус пользователя", example = "ACTIVE")
    private String status;
}