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
import ua.opnu.labwork2.Project;
import ua.opnu.labwork2.Task;
import ua.opnu.labwork2.User;
import ua.opnu.labwork2.dto.task.TaskCreateRequest;
import ua.opnu.labwork2.dto.task.TaskUpdateRequest;
import ua.opnu.labwork2.dto.task.TaskResponse;
import ua.opnu.labwork2.exceptions.ApiErrorResponse;
import ua.opnu.labwork2.exceptions.ResourceNotFoundException;
import ua.opnu.labwork2.services.ProjectService;
import ua.opnu.labwork2.services.TaskService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
@Tag(name = "Управління завданнями", description = "Операції для створення, редагування, перегляду, видалення завдань та зв'язування їх з проєктами")
public class TaskController {

    private final TaskService taskService;
    private final ProjectService projectService;

    @PostMapping
    @Operation(summary = "Створити нове завдання", description = "Додає нове завдання до системи та прив'язує його до проєкту, якщо вказано ID проєкту. Увага: не можна створити завдання у статусі DONE без виконавців.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Завдання успішно створено",
                    content = @Content(schema = @Schema(implementation = TaskResponse.class))),
            @ApiResponse(responseCode = "400", description = "Помилка валідації даних або порушення бізнес-правила (статус DONE без виконавців)",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Проєкт із вказаним ID не знайдено в базі даних",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskCreateRequest request) {
        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setPriority(request.getPriority());

        if (request.getProjectId() != null) {
            Project project = projectService.getProjectById(request.getProjectId());
            if (project == null) {
                throw new ResourceNotFoundException("Project with ID " + request.getProjectId() + " not found");
            }
            task.setProject(project);
        }

        Task savedTask = taskService.saveTask(task);
        return ResponseEntity.ok(convertToResponse(savedTask));
    }

    @GetMapping
    @Operation(summary = "Отримати список усіх завдань", description = "Повертає масив усіх наявних завдань у системі.")
    @ApiResponse(responseCode = "200", description = "Список завдань успішно отримано")
    public ResponseEntity<List<TaskResponse>> getAllTasks() {
        List<TaskResponse> responses = taskService.getAllTasks().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Отримати завдання за ID", description = "Повертає детальну інформацію про завдання на основі його унікального ідентифікатора.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Завдання успішно знайдено",
                    content = @Content(schema = @Schema(implementation = TaskResponse.class))),
            @ApiResponse(responseCode = "404", description = "Завдання з вказаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id) {
        Task task = taskService.getTaskById(id);
        if (task == null) {
            throw new ResourceNotFoundException("Task with ID " + id + " not found");
        }
        return ResponseEntity.ok(convertToResponse(task));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Оновити існуюче завдання", description = "Дозволяє змінити назву, опис, статус або пріоритет завдання за його ID. Переведення у статус DONE заблоковано, якщо до завдання не прив'язано жодного виконавця.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Завдання успішно оновлено",
                    content = @Content(schema = @Schema(implementation = TaskResponse.class))),
            @ApiResponse(responseCode = "400", description = "Невалідні вхідні дані або спроба встановити статус DONE без виконавців",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Завдання за вказаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<TaskResponse> updateTask(@PathVariable Long id, @Valid @RequestBody TaskUpdateRequest request) {
        Task task = taskService.getTaskById(id);
        if (task == null) {
            throw new ResourceNotFoundException("Task with ID " + id + " not found");
        }

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setPriority(request.getPriority());

        Task updatedTask = taskService.saveTask(task);
        return ResponseEntity.ok(convertToResponse(updatedTask));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Виделити завдання за ID", description = "Повністю видаляє завдання з бази даних за його первинним ключем.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Завдання успішно видалено (тіло відповіді порожнє)"),
            @ApiResponse(responseCode = "404", description = "Завдання за вказаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        Task task = taskService.getTaskById(id);
        if (task == null) {
            throw new ResourceNotFoundException("Task with ID " + id + " not found");
        }
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/project/{projectId}")
    @Operation(summary = "Отримати список завдань проєкту", description = "Повертає всі завдання, які закріплені за конкретним проєктом.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список завдань проєкту успішно отримано"),
            @ApiResponse(responseCode = "404", description = "Проєкт за вказаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<List<TaskResponse>> getTasksByProject(@PathVariable Long projectId) {
        Project project = projectService.getProjectById(projectId);
        if (project == null) {
            throw new ResourceNotFoundException("Project with ID " + projectId + " not found");
        }
        List<TaskResponse> responses = taskService.getTasksByProjectId(projectId).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}/users")
    @Operation(summary = "Отримати список виконавців завдання", description = "Повертає список користувачів (Entity), які призначені виконавцями для цього завдання.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список виконавців успішно отримано"),
            @ApiResponse(responseCode = "404", description = "Завдання за вказаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<List<User>> getTaskUsers(@PathVariable Long id) {
        Task task = taskService.getTaskById(id);
        if (task == null) {
            throw new ResourceNotFoundException("Task with ID " + id + " not found");
        }
        return ResponseEntity.ok(task.getUsers());
    }

    private TaskResponse convertToResponse(Task task) {
        TaskResponse response = new TaskResponse();
        response.setId(task.getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setStatus(task.getStatus());
        response.setPriority(task.getPriority());
        if (task.getProject() != null) {
            response.setProjectId(task.getProject().getId());
        }
        return response;
    }
}