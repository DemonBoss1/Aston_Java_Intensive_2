package com.userservice.presentation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Relation(collectionRelation = "users", itemRelation = "user")
@Schema(description = "DTO для ответа с информацией о пользователе")
public class UserResponseDto extends RepresentationModel<UserResponseDto> {

    @Schema(description = "Уникальный идентификатор пользователя", example = "1")
    private Long id;

    @Schema(description = "Email пользователя", example = "user@example.com")
    private String email;

    @Schema(description = "Имя пользователя", example = "Иван Иванов")
    private String username;

    @Schema(description = "Язык пользователя", example = "ru")
    private String language;

    @Schema(description = "Статус пользователя", example = "ACTIVE")
    private String status;

    @Schema(description = "Дата создания пользователя")
    private LocalDateTime createdAt;

    @Schema(description = "Дата последнего обновления пользователя")
    private LocalDateTime updatedAt;

    @JsonProperty("_stats")
    @Schema(description = "Статистика пользователя")
    private UserStats stats;

    public static UserResponseDtoBuilder builder() {
        return new UserResponseDtoBuilder();
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Статистика пользователя")
    public static class UserStats {
        @Schema(description = "Количество созданных записей", example = "5")
        private Integer createdCount;

        @Schema(description = "Количество обновлений", example = "3")
        private Integer updatedCount;

        @Schema(description = "Активность пользователя", example = "HIGH")
        private String activityLevel;
    }

    public static class UserResponseDtoBuilder {
        private Long id;
        private String email;
        private String username;
        private String language;
        private String status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private UserStats stats;

        UserResponseDtoBuilder() {
        }

        public UserResponseDtoBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public UserResponseDtoBuilder email(String email) {
            this.email = email;
            return this;
        }

        public UserResponseDtoBuilder username(String username) {
            this.username = username;
            return this;
        }

        public UserResponseDtoBuilder language(String language) {
            this.language = language;
            return this;
        }

        public UserResponseDtoBuilder status(String status) {
            this.status = status;
            return this;
        }

        public UserResponseDtoBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public UserResponseDtoBuilder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public UserResponseDtoBuilder stats(UserStats stats) {
            this.stats = stats;
            return this;
        }

        public UserResponseDto build() {
            UserResponseDto userResponseDto = new UserResponseDto();
            userResponseDto.setId(this.id);
            userResponseDto.setEmail(this.email);
            userResponseDto.setUsername(this.username);
            userResponseDto.setLanguage(this.language);
            userResponseDto.setStatus(this.status);
            userResponseDto.setCreatedAt(this.createdAt);
            userResponseDto.setUpdatedAt(this.updatedAt);
            userResponseDto.setStats(this.stats);
            return userResponseDto;
        }

        @Override
        public String toString() {
            return "UserResponseDto.UserResponseDtoBuilder(id=" + this.id + ", email=" + this.email + ", username=" + this.username + ", language=" + this.language + ", status=" + this.status + ", createdAt=" + this.createdAt + ", updatedAt=" + this.updatedAt + ", stats=" + this.stats + ")";
        }
    }
}