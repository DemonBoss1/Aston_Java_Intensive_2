package com.notificationservice.application.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.springframework.hateoas.Links;
import org.springframework.hateoas.RepresentationModel;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
@Schema(description = "Стандартный ответ API")
public class ApiResponseDto<T> extends RepresentationModel<ApiResponseDto<T>> {

    @Schema(
            description = "Флаг успешности операции",
            example = "true"
    )
    private boolean success;

    @Schema(description = "Данные ответа")
    private T data;

    @Schema(
            description = "Сообщение для пользователя",
            example = "Операция выполнена успешно"
    )
    private String message;

    @Schema(description = "Метаданные ответа")
    @JsonProperty("_metadata")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Metadata metadata;

    @Schema(description = "Ссылки HATEOAS")
    @JsonProperty("_links")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Links links;

    public ApiResponseDto(boolean success, T data, String message) {
        this.success = success;
        this.data = data;
        this.message = message;
        this.metadata = new Metadata(LocalDateTime.now());
    }

    public static <T> ApiResponseDto<T> success(T data) {
        return new ApiResponseDto<>(true, data, "Операция выполнена успешно");
    }

    public static <T> ApiResponseDto<T> success(T data, String message) {
        return new ApiResponseDto<>(true, data, message);
    }

    public static <T> ApiResponseDto<T> error(String message) {
        return new ApiResponseDto<>(false, null, message);
    }

    @Getter
    @Setter
    @Schema(description = "Метаданные ответа")
    public static class Metadata {

        @Schema(
                description = "Время формирования ответа",
                example = "2024-01-15T10:30:00"
        )
        private LocalDateTime timestamp;

        @Schema(
                description = "Версия API",
                example = "1.0.0"
        )
        private String apiVersion = "1.0.0";

        public Metadata(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }
    }
}