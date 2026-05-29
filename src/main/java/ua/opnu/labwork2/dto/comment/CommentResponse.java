package ua.opnu.labwork2.dto.comment;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "Модель відповіді з даними коментаря")
public class CommentResponse {

    @Schema(description = "Унікальний ідентифікатор коментаря в базі даних", example = "1")
    private Long id;

    @Schema(description = "Текст коментаря", example = "Чудова робота, рефакторинг шару DTO завершено успішно!")
    private String text;

    @Schema(description = "Дата та час створення коментаря сервера", example = "2026-05-29T15:45:00")
    private LocalDateTime createdDate;

    @Schema(description = "Ідентифікатор завдання, до якого належить коментар", example = "1")
    private Long taskId;

    @Schema(description = "Ідентифікатор користувача, який написав цей коментар", example = "1")
    private Long userId;
}