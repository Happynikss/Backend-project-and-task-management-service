package ua.opnu.labwork2.dto.project;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Модель даних для створення нового проєкту")
public class ProjectCreateRequest {

    @Schema(description = "Назва проєкту", example = "Тестовий проєкт", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Project name is required and cannot be empty")
    @Size(min = 2, max = 150, message = "Project name must be between 2 and 150 characters")
    private String name;

    @Schema(description = "Детальний опис проєкту", example = "Розробка нового модуля для автоматизації внутрішніх процесів", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Project description is required")
    @Size(min = 10, max = 2000, message = "Description must be between 10 and 2000 characters")
    private String description;

    @Schema(description = "Дата створення проєкту (згідно з бізнес-логікою не може бути в далекому майбутньому)", example = "2026-05-29", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Creation date is required")
    private LocalDate createdDate;
}