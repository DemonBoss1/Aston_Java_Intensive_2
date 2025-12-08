package com.notificationservice.domain.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Событие пользователя для отправки уведомлений")
public class UserEvent {

    @Schema(
            description = "Тип операции",
            required = true,
            allowableValues = {"CREATE", "DELETE"},
            example = "CREATE"
    )
    private String operation;

    @Schema(
            description = "Email адрес пользователя",
            required = true,
            example = "user@example.com"
    )
    private String email;

    @Schema(
            description = "Имя пользователя",
            required = true,
            example = "Иван Иванов"
    )
    private String username;

    @Schema(
            description = "Язык для уведомления",
            allowableValues = {"en", "ru", "es"},
            defaultValue = "en",
            example = "ru"
    )
    private String language;

    public static UserEvent create(String email, String username, String language) {
        return new UserEvent("CREATE", email, username, language);
    }

    public static UserEvent delete(String email, String username, String language) {
        return new UserEvent("DELETE", email, username, language);
    }

    public static UserEvent create(String email, String username) {
        return new UserEvent("CREATE", email, username, "en");
    }

    public static UserEvent delete(String email, String username) {
        return new UserEvent("DELETE", email, username, "en");
    }
}