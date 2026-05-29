package ua.opnu.labwork2.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Модель даних для оновлення профілю існуючого користувача")
public class UserUpdateRequest {

    @Schema(description = "Оновлене ім'я користувача", example = "Микита", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "First name cannot be empty")
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    private String firstName;

    @Schema(description = "Оновлене прізвище користувача", example = "Демешко", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Last name cannot be empty")
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    private String lastName;

    @Schema(description = "Нова електронна пошта (не повинна збігатися з поштою інших користувачів)", example = "new.email@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Email should be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @Schema(description = "Оновлена роль користувача в системі", example = "ADMIN", allowableValues = {"USER", "ADMIN"}, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Role cannot be empty")
    private String role;
}