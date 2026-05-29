package ua.opnu.labwork2.dto.comment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Модель даних для створення нового коментаря до завдання")
public class CommentCreateRequest {

    @Schema(description = "Текст коментаря", example = "Чудова робота, рефакторинг шару DTO завершено успішно!", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Comment text is required")
    @Size(min = 10, max = 2000, message = "Comment must be between 10 and 2000 characters")
    private String text;

    @Schema(description = "Ідентифікатор завдання, до якого додається коментар", example = "1")
    private Long taskId;

    @Schema(description = "Ідентифікатор користувача (автора), який залишає коментар", example = "1")
    private Long userId;
}