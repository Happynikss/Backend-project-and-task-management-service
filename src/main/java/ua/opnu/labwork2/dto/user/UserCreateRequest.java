package ua.opnu.labwork2.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Модель даних для створення нового користувача")
public class UserCreateRequest {

    @Schema(description = "Ім'я користувача", example = "Микита", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "First name is required and cannot be empty")
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    private String firstName;

    @Schema(description = "Прізвище користувача", example = "Демешко", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Last name is required and cannot be empty")
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    private String lastName;

    @Schema(description = "Електронна пошта (унікальна в системі)", example = "9335107@stud.op.edu.ua", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @Schema(description = "Роль користувача в системі", example = "USER", allowableValues = {"USER", "ADMIN"}, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Role is required")
    private String role;
}