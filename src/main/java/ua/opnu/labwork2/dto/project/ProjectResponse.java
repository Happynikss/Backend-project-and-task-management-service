package ua.opnu.labwork2.dto.project;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDate;

@Data
@Schema(description = "Модель відповіді з даними проєкту")
public class ProjectResponse {

    @Schema(description = "Унікальний ідентифікатор проєкту в базі даних", example = "1")
    private Long id;

    @Schema(description = "Назва проєкту", example = "Тестовий проєкт")
    private String name;

    @Schema(description = "Детальний опис проєкту", example = "Розробка нового модуля для автоматизації внутрішніх процесів")
    private String description;

    @Schema(description = "Дата створення проєкту", example = "2026-05-29")
    private LocalDate createdDate;
}