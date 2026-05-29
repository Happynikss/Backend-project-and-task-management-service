package ua.opnu.labwork2.dto.tag;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Модель даних для оновлення існуючого тегу")
public class TagUpdateRequest {

    @Schema(description = "Оновлена назва тегу", example = "Frontend", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Tag name cannot be empty")
    @Size(min = 2, max = 150, message = "Tag name must be between 2 and 150 characters")
    private String name;

    @Schema(description = "Оновлений детальний опис тегу", example = "Завдання, які стосуються розробки інтерфейсу користувача та клієнтської логіки", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Tag description cannot be empty")
    @Size(min = 10, max = 2000, message = "Description must be between 10 and 2000 characters")
    private String description;
}