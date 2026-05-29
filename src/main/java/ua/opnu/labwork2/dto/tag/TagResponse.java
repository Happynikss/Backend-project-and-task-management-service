package ua.opnu.labwork2.dto.tag;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Модель відповіді з даними тегу")
public class TagResponse {

    @Schema(description = "Унікальний ідентифікатор тегу в базі даних", example = "1")
    private Long id;

    @Schema(description = "Назва тегу", example = "Backend")
    private String name;

    @Schema(description = "Детальний опис тегу та його призначення", example = "Завдання, пов'язані з розробкою серверної логіки та архітектури бази даних")
    private String description;
}