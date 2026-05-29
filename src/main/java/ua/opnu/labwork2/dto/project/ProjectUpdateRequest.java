package ua.opnu.labwork2.dto.project;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Модель даних для оновлення існуючого проєкту")
public class ProjectUpdateRequest {

    @Schema(description = "Оновлена назва проєкту", example = "Оновлений тестовий проєкт", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Project name cannot be empty")
    @Size(min = 2, max = 150, message = "Project name must be between 2 and 150 characters")
    private String name;

    @Schema(description = "Оновлений детальний опис проєкту", example = "Модернізація та розширення функціоналу модуля автоматизації", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Project description cannot be empty")
    @Size(min = 10, max = 2000, message = "Description must be between 10 and 2000 characters")
    private String description;

    @Schema(description = "Оновлена дата створення проєкту (не може бути в далекому майбутньому)", example = "2026-05-29", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Creation date cannot be null")
    private LocalDate createdDate;
}