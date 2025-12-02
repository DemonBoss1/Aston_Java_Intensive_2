package com.userservice.presentation.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.RepresentationModel;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RestApiResponse<T> extends RepresentationModel<RestApiResponse<T>> {

    private boolean success;
    private T data;
    private String message;

    @JsonProperty("_metadata")
    private Metadata metadata;

    public RestApiResponse(boolean success, T data, String message) {
        this.success = success;
        this.data = data;
        this.message = message;
        this.metadata = new Metadata(LocalDateTime.now());
    }

    public static <T> RestApiResponse<T> success(T data) {
        return new RestApiResponse<>(true, data, "Операция выполнена успешно");
    }

    public static <T> RestApiResponse<T> success(T data, String message) {
        return new RestApiResponse<>(true, data, message);
    }

    public static <T> RestApiResponse<T> error(String message) {
        return new RestApiResponse<>(false, null, message);
    }

    public void setMetadata(Integer page, Integer size, Long totalElements, Integer totalPages) {
        this.metadata = new Metadata(
                LocalDateTime.now(),
                page,
                size,
                totalElements,
                totalPages
        );
    }

    @Data
    @NoArgsConstructor
    public static class Metadata {
        private LocalDateTime timestamp;
        private Integer page;
        private Integer size;
        private Long totalElements;
        private Integer totalPages;

        public Metadata(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }

        public Metadata(LocalDateTime timestamp, Integer page, Integer size, Long totalElements, Integer totalPages) {
            this.timestamp = timestamp;
            this.page = page;
            this.size = size;
            this.totalElements = totalElements;
            this.totalPages = totalPages;
        }
    }
}