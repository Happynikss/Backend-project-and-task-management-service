package ua.opnu.labwork2.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.opnu.labwork2.Tag;
import ua.opnu.labwork2.Task;
import ua.opnu.labwork2.dto.tag.TagCreateRequest;
import ua.opnu.labwork2.dto.tag.TagResponse;
import ua.opnu.labwork2.exceptions.ApiErrorResponse;
import ua.opnu.labwork2.exceptions.ResourceNotFoundException;
import ua.opnu.labwork2.services.TagService;
import ua.opnu.labwork2.services.TaskService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@io.swagger.v3.oas.annotations.tags.Tag(name = "Управління тегами", description = "Операції для створення, перегляду, видалення тегів та їхнього зв'язування із завданнями")
public class TagController {

    private final TagService tagService;
    private final TaskService taskService;

    @PostMapping("/tags")
    @Operation(summary = "Створити новий тег", description = "Додає новий унікальний тег (мітку) до системи для подальшого групування завдань. Назва тегу не повинна дублюватися.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Тег успішно створено",
                    content = @Content(schema = @Schema(implementation = TagResponse.class))),
            @ApiResponse(responseCode = "400", description = "Помилка валідації вхідних даних тегу",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Тег із такою назвою вже існує в системі",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<TagResponse> createTag(@Valid @RequestBody TagCreateRequest request) {
        Tag tag = new Tag();
        tag.setName(request.getName());
        tag.setDescription(request.getDescription());

        Tag savedTag = tagService.saveTag(tag);
        return ResponseEntity.ok(convertToResponse(savedTag));
    }

    @GetMapping("/tags")
    @Operation(summary = "Отримати список усіх тегів", description = "Повертає масив усіх наявних міток у системі.")
    @ApiResponse(responseCode = "200", description = "Список тегів успішно отримано")
    public ResponseEntity<List<TagResponse>> getAllTags() {
        List<TagResponse> responses = tagService.getAllTags().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/tags/{id}")
    @Operation(summary = "Отримати тег за ID", description = "Повертає повну інформацію про тег на основі його унікального ідентифікатора.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Тег успішно знайдено",
                    content = @Content(schema = @Schema(implementation = TagResponse.class))),
            @ApiResponse(responseCode = "404", description = "Тег із вказаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<TagResponse> getTagById(@PathVariable Long id) {
        Tag tag = tagService.getTagById(id);
        if (tag == null) {
            throw new ResourceNotFoundException("Tag with ID " + id + " not found");
        }
        return ResponseEntity.ok(convertToResponse(tag));
    }

    @DeleteMapping("/tags/{id}")
    @Operation(summary = "Видалити тег за ID", description = "Повністю видаляє мітку з бази даних за її первинним ключем.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Тег успішно видалено (тіло відповіді порожнє)"),
            @ApiResponse(responseCode = "404", description = "Тег за вказаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteTag(@PathVariable Long id) {
        Tag tag = tagService.getTagById(id);
        if (tag == null) {
            throw new ResourceNotFoundException("Tag with ID " + id + " not found");
        }
        tagService.deleteTag(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/tasks/{id}/tags/{tagId}")
    @Operation(summary = "Додати тег до завдання", description = "Встановлює зв'язок Many-to-Many між існуючим завданням та вказаним тегом.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Тег успішно додано до завдання",
                    content = @Content(schema = @Schema(implementation = String.class, example = "Tag 2 added to task 1"))),
            @ApiResponse(responseCode = "404", description = "Не знайдено завдання або тег за вказаними ідентифікаторами",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<String> addTagToTask(@PathVariable Long id, @PathVariable Long tagId) {
        Task task = taskService.getTaskById(id);
        if (task == null) {
            throw new ResourceNotFoundException("Task with ID " + id + " not found");
        }

        Tag tag = tagService.getTagById(tagId);
        if (tag == null) {
            throw new ResourceNotFoundException("Tag with ID " + tagId + " not found");
        }

        task.getTags().add(tag);
        taskService.saveTask(task);
        return ResponseEntity.ok("Tag " + tagId + " added to task " + id);
    }

    @DeleteMapping("/tasks/{id}/tags/{tagId}")
    @Operation(summary = "Видалити тег із завдання", description = "Розриває зв'язок між завданням та тегом. Сам тег при цьому не видаляється з бази даних.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Тег успішно видалено із завдання",
                    content = @Content(schema = @Schema(implementation = String.class, example = "Tag 2 removed from task 1"))),
            @ApiResponse(responseCode = "404", description = "Завдання не знайдено, або цей тег не був прив'язаний до вказаного завдання",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<String> removeTagFromTask(@PathVariable Long id, @PathVariable Long tagId) {
        Task task = taskService.getTaskById(id);
        if (task == null) {
            throw new ResourceNotFoundException("Task with ID " + id + " not found");
        }

        boolean removed = task.getTags().removeIf(t -> t.getId().equals(tagId));
        if (!removed) {
            throw new ResourceNotFoundException("Tag with ID " + tagId + " is not associated with task " + id);
        }

        taskService.saveTask(task);
        return ResponseEntity.ok("Tag " + tagId + " removed from task " + id);
    }

    private TagResponse convertToResponse(Tag tag) {
        TagResponse response = new TagResponse();
        response.setId(tag.getId());
        response.setName(tag.getName());
        response.setDescription(tag.getDescription());
        return response;
    }
}