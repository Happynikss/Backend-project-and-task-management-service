package ua.opnu.labwork2.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Модель відповіді з даними користувача")
public class UserResponse {

    @Schema(description = "Унікальний ідентифікатор користувача в базі даних", example = "1")
    private Long id;

    @Schema(description = "Ім'я користувача", example = "Микита")
    private String firstName;

    @Schema(description = "Прізвище користувача", example = "Демешко")
    private String lastName;

    @Schema(description = "Електронна пошта користувача", example = "9335107@stud.op.edu.ua")
    private String email;

    @Schema(description = "Поточна роль користувача в системі", example = "USER")
    private String role;
}