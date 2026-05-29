package ua.opnu.labwork2.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.opnu.labwork2.Comment;
import ua.opnu.labwork2.Task;
import ua.opnu.labwork2.User;
import ua.opnu.labwork2.dto.comment.CommentCreateRequest;
import ua.opnu.labwork2.dto.comment.CommentResponse;
import ua.opnu.labwork2.exceptions.ApiErrorResponse;
import ua.opnu.labwork2.exceptions.ResourceNotFoundException;
import ua.opnu.labwork2.services.CommentService;
import ua.opnu.labwork2.services.TaskService;
import ua.opnu.labwork2.services.UserService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@Tag(name = "Управління коментарями", description = "Операції для додавання, перегляду, видалення та модерації коментарів під завданнями")
public class CommentController {

    private final CommentService commentService;
    private final TaskService taskService;
    private final UserService userService;

    @PostMapping("/comments")
    @Operation(summary = "Додати новий коментар до завдання", description = "Створює текстовий коментар, прив'язуючи його до існуючого завдання та конкретного користувача (автора).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Коментар успішно додано",
                    content = @Content(schema = @Schema(implementation = CommentResponse.class))),
            @ApiResponse(responseCode = "400", description = "Помилка валідації тексту коментаря (короткий або пустий текст)",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Не знайдено вказане завдання або користувача-автора коментаря",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<CommentResponse> addComment(@Valid @RequestBody CommentCreateRequest request) {
        Comment comment = new Comment();
        comment.setContent(request.getText());

        if (request.getTaskId() != null) {
            Task task = taskService.getTaskById(request.getTaskId());
            if (task == null) {
                throw new ResourceNotFoundException("Task with ID " + request.getTaskId() + " not found");
            }
            comment.setTask(task);
        }

        if (request.getUserId() != null) {
            User user = userService.getUserById(request.getUserId());
            if (user == null) {
                throw new ResourceNotFoundException("User with ID " + request.getUserId() + " not found");
            }
            comment.setUser(user);
        }

        Comment savedComment = commentService.saveComment(comment);
        return ResponseEntity.ok(convertToResponse(savedComment));
    }

    @GetMapping("/comments")
    @Operation(summary = "Отримати список усіх коментарів", description = "Повертає глобальний масив усіх коментарів, залишених у системі.")
    @ApiResponse(responseCode = "200", description = "Список коментарів успішно отримано")
    public ResponseEntity<List<CommentResponse>> getAllComments() {
        List<CommentResponse> responses = commentService.getAllComments().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/comments/{id}")
    @Operation(summary = "Отримати коментар за ID", description = "Повертає інформацію про конкретний коментар на основі його ідентифікатора.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Коментар успішно знайдено",
                    content = @Content(schema = @Schema(implementation = CommentResponse.class))),
            @ApiResponse(responseCode = "404", description = "Коментар із вказаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<CommentResponse> getCommentById(@PathVariable Long id) {
        Comment comment = commentService.getAllComments().stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Comment with ID " + id + " not found"));

        return ResponseEntity.ok(convertToResponse(comment));
    }

    @DeleteMapping("/comments/{id}")
    @Operation(summary = "Видалити коментар за ID", description = "Повністю видаляє коментар із системи на основі його первинного ключа.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Коментар успішно видалено (тіло відповіді порожнє)"),
            @ApiResponse(responseCode = "404", description = "Коментар із вказаним ID не знайдено в базі даних",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteComment(@PathVariable Long id) {
        boolean exists = commentService.getAllComments().stream().anyMatch(c -> c.getId().equals(id));
        if (!exists) {
            throw new ResourceNotFoundException("Comment with ID " + id + " not found");
        }
        commentService.deleteComment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tasks/{id}/comments")
    @Operation(summary = "Отримати список коментарів до конкретного завдання", description = "Повертає масив усіх коментарів, які закріплені за обраним завданням.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список коментарів завдання успішно отримано"),
            @ApiResponse(responseCode = "404", description = "Завдання за вказаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<List<CommentResponse>> getCommentsByTask(@PathVariable Long id) {
        Task task = taskService.getTaskById(id);
        if (task == null) {
            throw new ResourceNotFoundException("Task with ID " + id + " not found");
        }
        List<CommentResponse> responses = commentService.getCommentsByTaskId(id).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    private CommentResponse convertToResponse(Comment comment) {
        CommentResponse response = new CommentResponse();
        response.setId(comment.getId());
        response.setText(comment.getContent());
        response.setCreatedDate(comment.getCreatedAt());
        if (comment.getTask() != null) {
            response.setTaskId(comment.getTask().getId());
        }
        if (comment.getUser() != null) {
            response.setUserId(comment.getUser().getId());
        }
        return response;
    }
}