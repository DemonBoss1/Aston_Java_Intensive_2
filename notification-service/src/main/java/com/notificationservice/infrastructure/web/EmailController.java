package com.notificationservice.infrastructure.web;

import com.notificationservice.application.dto.ApiResponseDto;
import com.notificationservice.application.dto.EmailRequest;
import com.notificationservice.application.service.EmailService;
import com.notificationservice.application.service.MessageService;
import com.notificationservice.domain.model.UserEvent;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.UriTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Map;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Slf4j
@RestController
@RequestMapping("/api/email")
@RequiredArgsConstructor
@Tag(name = "Email Notifications", description = "API для отправки email уведомлений")
public class EmailController {

    private final EmailService emailService;
    private final MessageService messageService;

    @Operation(
            summary = "Обработка события пользователя",
            description = """
            Обрабатывает события создания или удаления пользователя.
            Отправляет соответствующее email уведомление на основе события.
            
            Поддерживаемые операции:
            - CREATE: отправляет приветственное письмо
            - DELETE: отправляет письмо об удалении аккаунта
            """
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Событие успешно обработано",
                    content = @Content(schema = @Schema(implementation = ApiResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверный формат запроса"
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Внутренняя ошибка сервера"
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = "Сервис временно недоступен"
            )
    })
    @PostMapping("/user-event")
    @CircuitBreaker(name = "emailService", fallbackMethod = "handleUserEventFallback")
    @Retry(name = "emailService", fallbackMethod = "handleUserEventFallback")
    public ResponseEntity<ApiResponseDto<String>> handleUserEvent(
            @Parameter(
                    description = "Событие пользователя",
                    required = true,
                    schema = @Schema(implementation = UserEvent.class)
            )
            @Valid @RequestBody UserEvent event) {

        log.info("Received REST user event: {} for: {} with language: {}",
                event.getOperation(), event.getEmail(), event.getLanguage());

        try {
            emailService.handleUserEvent(event);

            ApiResponseDto<String> response = ApiResponseDto.success(
                    "Notification processed successfully",
                    "Событие пользователя успешно обработано"
            );

            // Добавляем HATEOAS ссылки
            response.add(linkTo(methodOn(EmailController.class)
                    .handleUserEvent(event)).withSelfRel());
            response.add(linkTo(methodOn(EmailController.class)
                    .sendEmail(new EmailRequest(), "en")).withRel("send-email"));

            String language = event.getLanguage() != null ? event.getLanguage() : "en";
            response.add(linkTo(methodOn(EmailController.class)
                    .sendWelcomeEmail(event.getEmail(), event.getUsername(), language))
                    .withRel("send-welcome"));
            response.add(linkTo(methodOn(EmailController.class)
                    .getSupportedLanguages()).withRel("supported-languages"));
            response.add(linkTo(methodOn(EmailController.class)
                    .health()).withRel("health"));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Failed to process REST user event for: {}", event.getEmail(), e);

            ApiResponseDto<String> response = ApiResponseDto.error(
                    "Failed to process notification: " + e.getMessage()
            );

            response.add(linkTo(methodOn(EmailController.class)
                    .health()).withRel("health"));

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    @Operation(
            summary = "Отправка произвольного email",
            description = "Отправляет произвольное email сообщение указанному получателю"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Email успешно отправлен"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверный email адрес или данные запроса"
            )
    })
    @PostMapping("/send")
    public ResponseEntity<ApiResponseDto<String>> sendEmail(
            @Parameter(
                    description = "Данные для отправки email",
                    required = true,
                    schema = @Schema(implementation = EmailRequest.class)
            )
            @Valid @RequestBody EmailRequest request,

            @Parameter(
                    description = "Язык email сообщения",
                    example = "en",
                    schema = @Schema(
                            allowableValues = {"en", "ru", "es"},
                            defaultValue = "en"
                    )
            )
            @RequestParam(value = "lang", required = false, defaultValue = "en") String lang) {

        log.info("Received email send request for: {} with language: {}",
                request.getTo(), lang);

        try {
            emailService.sendEmail(request.getTo(), request.getSubject(),
                    request.getMessage(), lang);

            ApiResponseDto<String> response = ApiResponseDto.success(
                    "Email sent successfully in " + lang,
                    "Email успешно отправлен на " + request.getTo()
            );

            // Добавляем HATEOAS ссылки
            response.add(linkTo(methodOn(EmailController.class)
                    .sendEmail(request, lang)).withSelfRel());
            response.add(linkTo(methodOn(EmailController.class)
                    .sendDirectEmail(request.getTo(), request.getSubject(),
                            request.getMessage(), lang))
                    .withRel("send-direct"));
            response.add(linkTo(methodOn(EmailController.class)
                    .getSupportedLanguages()).withRel("supported-languages"));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Failed to send email to: {}", request.getTo(), e);

            ApiResponseDto<String> response = ApiResponseDto.error(
                    "Failed to send email: " + e.getMessage()
            );

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    @Operation(
            summary = "Отправка приветственного письма",
            description = "Отправляет стандартное приветственное письмо новому пользователю"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Приветственное письмо успешно отправлено"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неподдерживаемый язык или неверные параметры"
            )
    })
    @PostMapping("/welcome")
    public ResponseEntity<ApiResponseDto<String>> sendWelcomeEmail(
            @Parameter(
                    description = "Email адрес получателя",
                    required = true,
                    example = "user@example.com"
            )
            @RequestParam String email,

            @Parameter(
                    description = "Имя пользователя",
                    required = true,
                    example = "Иван Иванов"
            )
            @RequestParam String username,

            @Parameter(
                    description = "Язык письма",
                    example = "ru",
                    schema = @Schema(
                            allowableValues = {"en", "ru", "es"},
                            defaultValue = "en"
                    )
            )
            @RequestParam(value = "lang", required = false, defaultValue = "en") String lang) {

        log.info("Sending welcome email to: {} in language: {}", email, lang);

        if (!messageService.isLocaleSupported(lang)) {
            ApiResponseDto<String> response = ApiResponseDto.error(
                    "Unsupported language: " + lang + ". Supported: en, ru, es"
            );

            response.add(linkTo(methodOn(EmailController.class)
                    .getSupportedLanguages()).withRel("supported-languages"));

            return ResponseEntity.badRequest()
                    .body(response);
        }

        try {
            emailService.sendWelcomeEmail(email, username, lang);

            ApiResponseDto<String> response = ApiResponseDto.success(
                    "Welcome email sent successfully in " + lang,
                    "Приветственное письмо отправлено на " + email
            );

            // Добавляем HATEOAS ссылки
            response.add(linkTo(methodOn(EmailController.class)
                    .sendWelcomeEmail(email, username, lang)).withSelfRel());
            response.add(linkTo(methodOn(EmailController.class)
                    .sendAccountDeletedEmail(email, username, lang))
                    .withRel("send-account-deleted"));
            response.add(linkTo(methodOn(EmailController.class)
                    .getSupportedLanguages()).withRel("supported-languages"));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Failed to send welcome email to: {}", email, e);

            ApiResponseDto<String> response = ApiResponseDto.error(
                    "Failed to send welcome email: " + e.getMessage()
            );

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    @Operation(
            summary = "Отправка письма об удалении аккаунта",
            description = "Отправляет стандартное письмо о удалении аккаунта пользователю"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Письмо об удалении аккаунта успешно отправлено"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неподдерживаемый язык или неверные параметры"
            )
    })
    @PostMapping("/account-deleted")
    public ResponseEntity<ApiResponseDto<String>> sendAccountDeletedEmail(
            @Parameter(
                    description = "Email адрес получателя",
                    required = true,
                    example = "user@example.com"
            )
            @RequestParam String email,

            @Parameter(
                    description = "Имя пользователя",
                    required = true,
                    example = "Иван Иванов"
            )
            @RequestParam String username,

            @Parameter(
                    description = "Язык письма",
                    example = "ru",
                    schema = @Schema(
                            allowableValues = {"en", "ru", "es"},
                            defaultValue = "en"
                    )
            )
            @RequestParam(value = "lang", required = false, defaultValue = "en") String lang) {

        log.info("Sending account deletion email to: {} in language: {}", email, lang);

        if (!messageService.isLocaleSupported(lang)) {
            ApiResponseDto<String> response = ApiResponseDto.error(
                    "Unsupported language: " + lang + ". Supported: en, ru, es"
            );

            response.add(linkTo(methodOn(EmailController.class)
                    .getSupportedLanguages()).withRel("supported-languages"));

            return ResponseEntity.badRequest()
                    .body(response);
        }

        try {
            emailService.sendAccountDeletedEmail(email, username, lang);

            ApiResponseDto<String> response = ApiResponseDto.success(
                    "Account deletion email sent successfully in " + lang,
                    "Письмо об удалении аккаунта отправлено на " + email
            );

            // Добавляем HATEOAS ссылки
            response.add(linkTo(methodOn(EmailController.class)
                    .sendAccountDeletedEmail(email, username, lang)).withSelfRel());
            response.add(linkTo(methodOn(EmailController.class)
                    .sendWelcomeEmail(email, username, lang))
                    .withRel("send-welcome"));
            response.add(linkTo(methodOn(EmailController.class)
                    .getSupportedLanguages()).withRel("supported-languages"));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Failed to send account deletion email to: {}", email, e);

            ApiResponseDto<String> response = ApiResponseDto.error(
                    "Failed to send account deletion email: " + e.getMessage()
            );

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    @Operation(
            summary = "Прямая отправка email через параметры",
            description = "Альтернативный метод отправки email через параметры URL (удобно для тестирования)"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Email успешно отправлен"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверные параметры запроса"
            )
    })
    @PostMapping("/direct")
    public ResponseEntity<ApiResponseDto<String>> sendDirectEmail(
            @Parameter(
                    description = "Email получателя",
                    required = true,
                    example = "test@example.com"
            )
            @RequestParam String to,

            @Parameter(
                    description = "Тема письма",
                    required = true,
                    example = "Test Subject"
            )
            @RequestParam String subject,

            @Parameter(
                    description = "Текст письма",
                    required = true,
                    example = "This is a test message"
            )
            @RequestParam String message,

            @Parameter(
                    description = "Язык письма",
                    example = "en",
                    schema = @Schema(
                            allowableValues = {"en", "ru", "es"},
                            defaultValue = "en"
                    )
            )
            @RequestParam(value = "lang", required = false, defaultValue = "en") String lang) {

        log.info("Received direct email request for: {} in language: {}", to, lang);

        try {
            emailService.sendEmail(to, subject, message, lang);

            ApiResponseDto<String> response = ApiResponseDto.success(
                    "Email sent successfully in " + lang,
                    "Email успешно отправлен на " + to
            );

            // Добавляем HATEOAS ссылки
            response.add(linkTo(methodOn(EmailController.class)
                    .sendDirectEmail(to, subject, message, lang)).withSelfRel());
            response.add(linkTo(methodOn(EmailController.class)
                    .sendEmail(new EmailRequest(), lang)).withRel("send-json"));
            response.add(linkTo(methodOn(EmailController.class)
                    .getSupportedLanguages()).withRel("supported-languages"));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Failed to send direct email to: {}", to, e);

            ApiResponseDto<String> response = ApiResponseDto.error(
                    "Failed to send email: " + e.getMessage()
            );

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(response);
        }
    }

    @Operation(
            summary = "Получение списка поддерживаемых языков",
            description = "Возвращает список языков, поддерживаемых для отправки email"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список языков успешно получен"
            )
    })
    @GetMapping("/supported-languages")
    public ResponseEntity<ApiResponseDto<List<LanguageInfo>>> getSupportedLanguages() {

        List<LanguageInfo> languages = messageService.getSupportedLocales().stream()
                .map(locale -> {
                    String displayName = messageService.getMessage(
                            "language." + locale.getLanguage(),
                            locale
                    );
                    return new LanguageInfo(
                            locale.getLanguage(),
                            displayName,
                            locale.getDisplayName(locale)
                    );
                })
                .toList();

        ApiResponseDto<List<LanguageInfo>> response = ApiResponseDto.success(
                languages,
                "Поддерживаемые языки получены"
        );

        // Добавляем HATEOAS ссылки
        response.add(linkTo(methodOn(EmailController.class)
                .getSupportedLanguages()).withSelfRel());

        for (LanguageInfo language : languages) {
            // Создаем UriTemplate для ссылки с параметрами
            String uriTemplate = UriComponentsBuilder.fromUriString(
                    linkTo(methodOn(EmailController.class)
                            .sendWelcomeEmail("{email}", "{username}", language.code())).toUri().toString()
            ).build().toUriString();

            Link languageLink = Link.of(
                    UriTemplate.of(uriTemplate),
                    "send-welcome-" + language.code()
            ).withTitle("Отправить приветственное письмо на " + language.displayName());

            response.add(languageLink);
        }

        response.add(linkTo(methodOn(EmailController.class)
                .health()).withRel("health"));

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Проверка состояния сервиса",
            description = "Проверяет, что email сервис работает корректно"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Сервис работает нормально"
            )
    })
    @GetMapping("/health")
    public ResponseEntity<ApiResponseDto<Map<String, Object>>> health() {

        Map<String, Object> healthInfo = Map.of(
                "status", "UP",
                "service", "Email Notification Service",
                "timestamp", System.currentTimeMillis()
        );

        ApiResponseDto<Map<String, Object>> response = ApiResponseDto.success(
                healthInfo,
                "Email service is running"
        );

        // Добавляем HATEOAS ссылки
        response.add(linkTo(methodOn(EmailController.class)
                .health()).withSelfRel());
        response.add(linkTo(methodOn(EmailController.class)
                .getSupportedLanguages()).withRel("supported-languages"));
        response.add(linkTo(methodOn(EmailController.class)
                .sendWelcomeEmail("test@example.com", "Test User", "en"))
                .withRel("test-welcome-email"));
        response.add(linkTo(methodOn(EmailController.class)
                .sendDirectEmail("test@example.com", "Test", "Test message", "en"))
                .withRel("test-direct-email"));

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Документация API",
            description = "Перенаправляет на Swagger UI документацию"
    )
    @GetMapping("/docs")
    public ResponseEntity<Void> redirectToSwagger() {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(java.net.URI.create("/swagger-ui.html"))
                .build();
    }

    @Operation(
            summary = "Корневой эндпоинт API",
            description = "Возвращает основные ссылки для навигации по API"
    )
    @GetMapping
    public ResponseEntity<ApiResponseDto<Map<String, String>>> getApiRoot() {

        Map<String, String> apiInfo = Map.of(
                "name", "Email Notification Service API",
                "version", "1.0.0",
                "description", "API для отправки email уведомлений"
        );

        ApiResponseDto<Map<String, String>> response = ApiResponseDto.success(
                apiInfo,
                "Добро пожаловать в Email Notification Service API"
        );

        // Добавляем HATEOAS ссылки для навигации
        response.add(linkTo(methodOn(EmailController.class).getApiRoot()).withSelfRel());
        response.add(linkTo(methodOn(EmailController.class).health()).withRel("health"));
        response.add(linkTo(methodOn(EmailController.class).getSupportedLanguages()).withRel("supported-languages"));
        response.add(linkTo(methodOn(EmailController.class).sendWelcomeEmail("example@test.com", "Test User", "en"))
                .withRel("send-welcome").expand());
        response.add(linkTo(methodOn(EmailController.class).handleUserEvent(new UserEvent()))
                .withRel("handle-user-event").expand());
        response.add(Link.of("/swagger-ui.html", "api-docs").withTitle("Swagger UI документация"));
        response.add(Link.of("/api-docs", "openapi-spec").withTitle("OpenAPI спецификация"));

        return ResponseEntity.ok(response);
    }

    private record LanguageInfo(String code, String displayName, String nativeName) {}
}