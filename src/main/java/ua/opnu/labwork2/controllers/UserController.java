package ua.opnu.labwork2.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.opnu.labwork2.Task;
import ua.opnu.labwork2.User;
import ua.opnu.labwork2.dto.user.UserCreateRequest;
import ua.opnu.labwork2.dto.user.UserUpdateRequest;
import ua.opnu.labwork2.dto.user.UserResponse;
import ua.opnu.labwork2.exceptions.ApiErrorResponse;
import ua.opnu.labwork2.exceptions.ResourceNotFoundException;
import ua.opnu.labwork2.services.UserService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Управління користувачами", description = "Операції для реєстрації, оновлення профілів, перегляду та видаления користувачів системи")
public class UserController {

    private final UserService userService;

    @PostMapping
    @Operation(summary = "Реєстрація нового користувача", description = "Створює новий обліковий запис у системі. Електронна пошта (email) має бути унікальною.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Користувача успішно створено",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Помилка валідації вхідних даних (пусті поля, некоректний формат email)",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Користувач із такою електронною поштою вже існує",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserCreateRequest request) {
        User user = new User();
        user.setUsername(request.getFirstName() + " " + request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword("default_password_123");

        User savedUser = userService.saveUser(user);
        return ResponseEntity.ok(convertToResponse(savedUser));
    }

    @GetMapping
    @Operation(summary = "Отримати список усіх користувачів", description = "Повертає масив усіх зареєстрованих користувачів у системі.")
    @ApiResponse(responseCode = "200", description = "Список користувачів успішно отримано")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> responses = userService.getAllUsers().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Отримати користувача за ID", description = "Повертає детальну інформацію про користувача на основі його унікального ідентифікатора.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Користувача успішно знайдено",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "404", description = "Користувача з вказаним ID не знайдено в системі",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user == null) {
            throw new ResourceNotFoundException("User with ID " + id + " not found");
        }
        return ResponseEntity.ok(convertToResponse(user));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Оновити дані користувача", description = "Дозволяє змінити ім'я, прізвище або email існуючого користувача за його ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Дані користувача успішно оновлено",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Невалідні вхідні дані запиту",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Користувача за вказаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Новий email вже зайнятий іншим користувачем",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        User user = userService.getUserById(id);
        if (user == null) {
            throw new ResourceNotFoundException("User with ID " + id + " not found");
        }

        user.setUsername(request.getFirstName() + " " + request.getLastName());
        user.setEmail(request.getEmail());

        User updatedUser = userService.saveUser(user);
        return ResponseEntity.ok(convertToResponse(updatedUser));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити користувача за ID", description = "Повністю видаляє користувача з бази даних. Видалення буде заблоковано, якщо за користувачем закріплені активні завдання.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Користувача успішно видалено (тіло відповіді порожнє)"),
            @ApiResponse(responseCode = "404", description = "Користувача за вказаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Неможливо видалити користувача, оскільки він має активні завдання (конфлікт бізнес-логіки)",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user == null) {
            throw new ResourceNotFoundException("User with ID " + id + " not found");
        }
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/tasks")
    @Operation(summary = "Отримати список завдання користувача", description = "Повертає перелік усіх завдань, які закріплені за цим користувачем.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список завдань успішно отримано"),
            @ApiResponse(responseCode = "404", description = "Користувача за вказаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<List<Task>> getUserTasks(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user == null) {
            throw new ResourceNotFoundException("User with ID " + id + " not found");
        }
        return ResponseEntity.ok(user.getTasks());
    }

    private UserResponse convertToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setEmail(user.getEmail());

        if (user.getUsername() != null && user.getUsername().contains(" ")) {
            String[] parts = user.getUsername().split(" ", 2);
            response.setFirstName(parts[0]);
            response.setLastName(parts[1]);
        } else {
            response.setFirstName(user.getUsername());
            response.setLastName("");
        }

        response.setRole("USER");
        return response;
    }
}