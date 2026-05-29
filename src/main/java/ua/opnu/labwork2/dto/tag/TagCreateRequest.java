package ua.opnu.labwork2.dto.tag;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Модель даних для створення нового тегу")
public class TagCreateRequest {

    @Schema(description = "Назва тегу (повинна бути унікальною)", example = "Backend", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Tag name is required")
    @Size(min = 2, max = 150, message = "Tag name must be between 2 and 150 characters")
    private String name;

    @Schema(description = "Детальний опис призначення тегу", example = "Завдання, пов'язані з розробкою серверної логіки та архітектури бази даних", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Tag description is required")
    @Size(min = 10, max = 2000, message = "Description must be between 10 and 2000 characters")
    private String description;
}