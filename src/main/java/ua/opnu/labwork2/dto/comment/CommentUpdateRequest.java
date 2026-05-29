package ua.opnu.labwork2.dto.comment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Модель даних для оновлення тексту існуючого коментаря")
public class CommentUpdateRequest {

    @Schema(description = "Оновлений текст коментаря", example = "Виправлено: рефакторинг шару DTO завершено повністю, усі тести зелені.", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Comment text cannot be empty")
    @Size(min = 10, max = 2000, message = "Comment must be between 10 and 2000 characters")
    private String text;
}