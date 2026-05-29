package ua.opnu.labwork2.exceptions;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "Уніфікована структура відповіді сервера у разі виникнення помилки")
public record ApiErrorResponse(

        @Schema(description = "Мітка часу, коли сталася помилка", example = "2026-05-25T10:49:23")
        LocalDateTime timestamp,

        @Schema(description = "HTTP статус-код помилки", example = "400")
        int status,

        @Schema(description = "Офіційне текстове найменування HTTP помилки", example = "Bad Request")
        String error,

        @Schema(description = "Деталізоване повідомлення про причину збою", example = "Validation failed")
        String message,

        @Schema(description = "Відносний шлях ендпоінту, на якому стався збій", example = "/api/users")
        String path,

        @Schema(description = "Перелік конкретних помилок валідації полів (якщо доступно)", example = "{\"email\": \"Email should be valid\"}")
        Map<String, String> errors
) {}