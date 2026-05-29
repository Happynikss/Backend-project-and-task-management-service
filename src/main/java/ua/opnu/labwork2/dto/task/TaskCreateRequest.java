package ua.opnu.labwork2.dto.task;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Модель даних для створення нового завдання")
public class TaskCreateRequest {

    @Schema(description = "Назва завдання", example = "Реалізувати DTO шар", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Task title is required")
    @Size(min = 2, max = 150, message = "Task title must be between 2 and 150 characters")
    private String title;

    @Schema(description = "Детальний опис завдання", example = "Створити класи запитів та відповідей для всіх контролерів", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Task description is required")
    @Size(min = 10, max = 2000, message = "Description must be between 10 and 2000 characters")
    private String description;

    @Schema(description = "Поточний статус завдання", example = "OPEN", allowableValues = {"OPEN", "IN_PROGRESS", "DONE"}, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Status is required")
    private String status;

    @Schema(description = "Пріоритет виконання завдання", example = "HIGH", allowableValues = {"LOW", "MEDIUM", "HIGH"}, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Priority is required")
    private String priority;

    @Schema(description = "Ідентифікатор проєкту, до якого прикріплюється завдання", example = "1")
    private Long projectId;
}