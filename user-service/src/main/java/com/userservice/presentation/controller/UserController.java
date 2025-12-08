package com.userservice.presentation.controller;

import com.userservice.application.dto.CreateUserRequest;
import com.userservice.application.dto.UpdateUserRequest;
import com.userservice.application.dto.UserResponse;
import com.userservice.application.service.UserService;
import com.userservice.presentation.dto.RestApiResponse;
import com.userservice.presentation.dto.UserResponseDto;
import com.userservice.presentation.exception.UserNotFoundException;
import com.userservice.presentation.mapper.PresentationUserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "API для управления пользователями")
public class UserController {

    private final UserService userService;
    private final PresentationUserMapper userMapper;

    @Operation(
            summary = "Создать нового пользователя",
            description = "Создает нового пользователя с предоставленными данными"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Пользователь успешно создан",
                    content = @Content(schema = @Schema(implementation = UserResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверные входные данные"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Пользователь с таким email уже существует"
            )
    })
    @PostMapping
    public ResponseEntity<RestApiResponse<UserResponseDto>> createUser(
            @Parameter(description = "Данные для создания пользователя", required = true)
            @Valid @RequestBody CreateUserRequest request) {

        UserResponse user = userService.createUser(request);
        UserResponseDto userDto = userMapper.toDto(user);

        userDto.add(linkTo(methodOn(UserController.class).getUserById(userDto.getId())).withSelfRel());
        userDto.add(linkTo(methodOn(UserController.class).updateUser(userDto.getId(), new UpdateUserRequest()))
                .withRel("update"));
        userDto.add(linkTo(methodOn(UserController.class).deleteUser(userDto.getId())).withRel("delete"));
        userDto.add(linkTo(methodOn(UserController.class).getUserByEmail(userDto.getEmail())).withRel("by-email"));
        userDto.add(linkTo(methodOn(UserController.class).getAllUsers(0, 10, "createdAt", "desc"))
                .withRel("all-users"));

        RestApiResponse<UserResponseDto> response = RestApiResponse.success(
                userDto,
                "Пользователь успешно создан"
        );

        response.add(linkTo(methodOn(UserController.class).createUser(request)).withSelfRel());
        response.add(linkTo(methodOn(UserController.class).getAllUsers(0, 10, "createdAt", "desc"))
                .withRel(IanaLinkRelations.COLLECTION));

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @Operation(
            summary = "Получить всех пользователей",
            description = "Возвращает список пользователей с поддержкой пагинации и сортировки"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список пользователей успешно получен",
                    content = @Content(schema = @Schema(implementation = UserResponseDto.class))
            )
    })
    @GetMapping
    public ResponseEntity<RestApiResponse<CollectionModel<UserResponseDto>>> getAllUsers(
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Размер страницы", example = "10")
            @RequestParam(defaultValue = "10") int size,

            @Parameter(description = "Поле для сортировки", example = "createdAt")
            @RequestParam(defaultValue = "createdAt") String sortBy,

            @Parameter(description = "Направление сортировки (asc/desc)", example = "desc")
            @RequestParam(defaultValue = "desc") String sortDirection) {

        List<UserResponse> users = userService.getAllUsers();
        List<UserResponseDto> userDtos = users.stream()
                .map(userMapper::toDto)
                .collect(Collectors.toList());

        int start = Math.min(page * size, userDtos.size());
        int end = Math.min((page + 1) * size, userDtos.size());
        List<UserResponseDto> paginatedUsers = userDtos.subList(start, end);

        List<UserResponseDto> usersWithLinks = paginatedUsers.stream()
                .map(user -> {
                    user.add(linkTo(methodOn(UserController.class).getUserById(user.getId())).withSelfRel());
                    user.add(linkTo(methodOn(UserController.class).updateUser(user.getId(), new UpdateUserRequest()))
                            .withRel("update"));
                    user.add(linkTo(methodOn(UserController.class).deleteUser(user.getId())).withRel("delete"));
                    return user;
                })
                .collect(Collectors.toList());

        CollectionModel<UserResponseDto> collectionModel = CollectionModel.of(usersWithLinks);

        collectionModel.add(linkTo(methodOn(UserController.class)
                .getAllUsers(page, size, sortBy, sortDirection)).withSelfRel());

        if (page > 0) {
            collectionModel.add(linkTo(methodOn(UserController.class)
                    .getAllUsers(page - 1, size, sortBy, sortDirection))
                    .withRel(IanaLinkRelations.PREV));
        }

        if (end < userDtos.size()) {
            collectionModel.add(linkTo(methodOn(UserController.class)
                    .getAllUsers(page + 1, size, sortBy, sortDirection))
                    .withRel(IanaLinkRelations.NEXT));
        }

        collectionModel.add(linkTo(methodOn(UserController.class).createUser(new CreateUserRequest()))
                .withRel("create"));

        RestApiResponse<CollectionModel<UserResponseDto>> response = RestApiResponse.success(collectionModel);

        response.setMetadata(
                page,
                size,
                (long) userDtos.size(),
                (int) Math.ceil((double) userDtos.size() / size)
        );

        response.add(linkTo(methodOn(UserController.class)
                .getAllUsers(page, size, sortBy, sortDirection)).withSelfRel());

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Получить пользователя по ID",
            description = "Возвращает информацию о пользователе по его уникальному идентификатору"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Пользователь найден",
                    content = @Content(schema = @Schema(implementation = UserResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден"
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<RestApiResponse<UserResponseDto>> getUserById(
            @Parameter(description = "ID пользователя", required = true, example = "1")
            @PathVariable("id") Long id) {

        Optional<UserResponse> userOpt = userService.getUserById(id);

        if (userOpt.isEmpty()) {
            throw new UserNotFoundException("Пользователь не найден с id: " + id);
        }

        UserResponseDto userDto = userMapper.toDto(userOpt.get());

        userDto.add(linkTo(methodOn(UserController.class).getUserById(id)).withSelfRel());
        userDto.add(linkTo(methodOn(UserController.class).updateUser(id, new UpdateUserRequest()))
                .withRel("update"));
        userDto.add(linkTo(methodOn(UserController.class).deleteUser(id)).withRel("delete"));
        userDto.add(linkTo(methodOn(UserController.class).getUserByEmail(userDto.getEmail())).withRel("by-email"));
        userDto.add(linkTo(methodOn(UserController.class).getAllUsers(0, 10, "createdAt", "desc"))
                .withRel("all-users"));

        RestApiResponse<UserResponseDto> response = RestApiResponse.success(userDto);

        response.add(linkTo(methodOn(UserController.class).getUserById(id)).withSelfRel());
        response.add(linkTo(methodOn(UserController.class).getAllUsers(0, 10, "createdAt", "desc"))
                .withRel(IanaLinkRelations.COLLECTION));

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Получить пользователя по email",
            description = "Возвращает информацию о пользователе по его email адресу"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Пользователь найден",
                    content = @Content(schema = @Schema(implementation = UserResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден"
            )
    })
    @GetMapping("/email/{email}")
    public ResponseEntity<RestApiResponse<UserResponseDto>> getUserByEmail(
            @Parameter(description = "Email пользователя", required = true, example = "user@example.com")
            @PathVariable("email") String email) {

        Optional<UserResponse> userOpt = userService.getUserByEmail(email);

        if (userOpt.isEmpty()) {
            throw new UserNotFoundException("Пользователь не найден с email: " + email);
        }

        UserResponseDto userDto = userMapper.toDto(userOpt.get());

        userDto.add(linkTo(methodOn(UserController.class).getUserByEmail(email)).withSelfRel());
        userDto.add(linkTo(methodOn(UserController.class).getUserById(userDto.getId())).withRel("by-id"));
        userDto.add(linkTo(methodOn(UserController.class).updateUser(userDto.getId(), new UpdateUserRequest()))
                .withRel("update"));
        userDto.add(linkTo(methodOn(UserController.class).deleteUser(userDto.getId())).withRel("delete"));
        userDto.add(linkTo(methodOn(UserController.class).getAllUsers(0, 10, "createdAt", "desc"))
                .withRel("all-users"));

        RestApiResponse<UserResponseDto> response = RestApiResponse.success(userDto);

        response.add(linkTo(methodOn(UserController.class).getUserByEmail(email)).withSelfRel());
        response.add(linkTo(methodOn(UserController.class).getAllUsers(0, 10, "createdAt", "desc"))
                .withRel(IanaLinkRelations.COLLECTION));

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Обновить пользователя",
            description = "Обновляет информацию о существующем пользователе"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Пользователь успешно обновлен",
                    content = @Content(schema = @Schema(implementation = UserResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Неверные входные данные или несоответствие ID"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден"
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<RestApiResponse<UserResponseDto>> updateUser(
            @Parameter(description = "ID пользователя", required = true, example = "1")
            @PathVariable("id") Long id,

            @Parameter(description = "Данные для обновления пользователя", required = true)
            @Valid @RequestBody UpdateUserRequest request) {

        if (!id.equals(request.getId())) {
            throw new IllegalArgumentException("ID в пути и в теле запроса должны совпадать");
        }

        UserResponse user = userService.updateUser(request);
        UserResponseDto userDto = userMapper.toDto(user);

        userDto.add(linkTo(methodOn(UserController.class).getUserById(id)).withSelfRel());
        userDto.add(linkTo(methodOn(UserController.class).updateUser(id, request)).withRel("update"));
        userDto.add(linkTo(methodOn(UserController.class).deleteUser(id)).withRel("delete"));
        userDto.add(linkTo(methodOn(UserController.class).getUserByEmail(userDto.getEmail())).withRel("by-email"));
        userDto.add(linkTo(methodOn(UserController.class).getAllUsers(0, 10, "createdAt", "desc"))
                .withRel("all-users"));

        RestApiResponse<UserResponseDto> response = RestApiResponse.success(
                userDto,
                "Пользователь успешно обновлен"
        );

        response.add(linkTo(methodOn(UserController.class).updateUser(id, request)).withSelfRel());
        response.add(linkTo(methodOn(UserController.class).getUserById(id)).withRel("user"));

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Удалить пользователя",
            description = "Удаляет пользователя по его ID"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Пользователь успешно удален"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден"
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<RestApiResponse<Void>> deleteUser(
            @Parameter(description = "ID пользователя", required = true, example = "1")
            @PathVariable("id") Long id) {

        boolean deleted = userService.deleteUser(id);

        if (!deleted) {
            throw new UserNotFoundException("Пользователь не найден с id: " + id);
        }

        RestApiResponse<Void> response = RestApiResponse.success(
                null,
                "Пользователь успешно удален"
        );

        response.add(linkTo(methodOn(UserController.class).getAllUsers(0, 10, "createdAt", "desc"))
                .withRel("all-users"));
        response.add(linkTo(methodOn(UserController.class).createUser(new CreateUserRequest()))
                .withRel("create-user"));

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(response);
    }

    @Operation(
            summary = "Поиск пользователей",
            description = "Поиск пользователей по различным критериям"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Результаты поиска",
                    content = @Content(schema = @Schema(implementation = UserResponseDto.class))
            )
    })
    @GetMapping("/search")
    public ResponseEntity<RestApiResponse<CollectionModel<UserResponseDto>>> searchUsers(
            @Parameter(description = "Поисковый запрос", example = "Иван")
            @RequestParam(required = false) String query,

            @Parameter(description = "Статус пользователя", example = "ACTIVE")
            @RequestParam(required = false) String status,

            @Parameter(description = "Язык пользователя", example = "ru")
            @RequestParam(required = false) String language,

            @Parameter(description = "Номер страницы", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Размер страницы", example = "10")
            @RequestParam(defaultValue = "10") int size) {

        List<UserResponse> users = userService.getAllUsers();
        List<UserResponseDto> userDtos = users.stream()
                .map(userMapper::toDto)
                .collect(Collectors.toList());

        List<UserResponseDto> filteredUsers = userDtos.stream()
                .filter(user -> {
                    boolean matches = true;
                    if (query != null && !query.isEmpty()) {
                        matches &= user.getUsername().toLowerCase().contains(query.toLowerCase()) ||
                                user.getEmail().toLowerCase().contains(query.toLowerCase());
                    }
                    if (status != null && !status.isEmpty()) {
                        matches &= status.equalsIgnoreCase(user.getStatus());
                    }
                    if (language != null && !language.isEmpty()) {
                        matches &= language.equalsIgnoreCase(user.getLanguage());
                    }
                    return matches;
                })
                .collect(Collectors.toList());

        int start = Math.min(page * size, filteredUsers.size());
        int end = Math.min((page + 1) * size, filteredUsers.size());
        List<UserResponseDto> paginatedUsers = filteredUsers.subList(start, end);

        List<UserResponseDto> usersWithLinks = paginatedUsers.stream()
                .map(user -> {
                    user.add(linkTo(methodOn(UserController.class).getUserById(user.getId())).withSelfRel());
                    return user;
                })
                .collect(Collectors.toList());

        CollectionModel<UserResponseDto> collectionModel = CollectionModel.of(usersWithLinks);

        collectionModel.add(linkTo(methodOn(UserController.class)
                .searchUsers(query, status, language, page, size)).withSelfRel());

        if (page > 0) {
            collectionModel.add(linkTo(methodOn(UserController.class)
                    .searchUsers(query, status, language, page - 1, size))
                    .withRel(IanaLinkRelations.PREV));
        }

        if (end < filteredUsers.size()) {
            collectionModel.add(linkTo(methodOn(UserController.class)
                    .searchUsers(query, status, language, page + 1, size))
                    .withRel(IanaLinkRelations.NEXT));
        }

        RestApiResponse<CollectionModel<UserResponseDto>> response = RestApiResponse.success(collectionModel);

        response.setMetadata(
                page,
                size,
                (long) filteredUsers.size(),
                (int) Math.ceil((double) filteredUsers.size() / size)
        );

        response.add(linkTo(methodOn(UserController.class)
                .searchUsers(query, status, language, page, size)).withSelfRel());

        return ResponseEntity.ok(response);
    }
}