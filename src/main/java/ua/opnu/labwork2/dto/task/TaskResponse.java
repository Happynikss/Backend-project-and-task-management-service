package ua.opnu.labwork2.dto.task;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Модель відповіді з даними завдання")
public class TaskResponse {

    @Schema(description = "Унікальний ідентифікатор завдання в базі даних", example = "1")
    private Long id;

    @Schema(description = "Назва завдання", example = "Реалізувати DTO шар")
    private String title;

    @Schema(description = "Детальний опис завдання", example = "Створити класи запитів та відповідей для всіх контролерів")
    private String description;

    @Schema(description = "Поточний статус завдання", example = "OPEN")
    private String status;

    @Schema(description = "Пріоритет виконання завдання", example = "HIGH")
    private String priority;

    @Schema(description = "Ідентифікатор проєкту, до якого належить завдання", example = "1")
    private Long projectId;
}