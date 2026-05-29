package ua.opnu.labwork2.dto.task;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Модель даних для оновлення існуючого завдання")
public class TaskUpdateRequest {

    @Schema(description = "Оновлена назва завдання", example = "Реалізувати DTO шар", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Task title cannot be empty")
    @Size(min = 2, max = 150, message = "Task title must be between 2 and 150 characters")
    private String title;

    @Schema(description = "Оновлений детальний опис завдання", example = "Створити класи запитів та відповідей для всіх контролерів", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Task description cannot be empty")
    @Size(min = 10, max = 2000, message = "Description must be between 10 and 2000 characters")
    private String description;

    @Schema(description = "Новий статус завдання", example = "IN_PROGRESS", allowableValues = {"OPEN", "IN_PROGRESS", "DONE"}, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Status cannot be empty")
    private String status;

    @Schema(description = "Новий пріоритет виконання завдання", example = "MEDIUM", allowableValues = {"LOW", "MEDIUM", "HIGH"}, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Priority cannot be empty")
    private String priority;
}