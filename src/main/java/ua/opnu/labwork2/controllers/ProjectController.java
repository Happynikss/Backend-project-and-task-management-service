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
import ua.opnu.labwork2.dto.project.ProjectCreateRequest;
import ua.opnu.labwork2.dto.project.ProjectUpdateRequest;
import ua.opnu.labwork2.dto.project.ProjectResponse;
import ua.opnu.labwork2.exceptions.ApiErrorResponse;
import ua.opnu.labwork2.exceptions.ResourceNotFoundException;
import ua.opnu.labwork2.services.ProjectService;
import ua.opnu.labwork2.services.TaskService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
@Tag(name = "Управління проєктами", description = "Операції для створення, редагування, перегляду та видалення проєктів системи")
public class ProjectController {

    private final ProjectService projectService;
    private final TaskService taskService;

    @PostMapping
    @Operation(summary = "Створити новий проєкт", description = "Додає новий проєкт до системи. Дата створення проєкту (createdDate) обов'язково перевіряється і не може бути в майбутньому.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Проєкт успішно створено",
                    content = @Content(schema = @Schema(implementation = ProjectResponse.class))),
            @ApiResponse(responseCode = "400", description = "Помилка валідації або спроба вказати дату створення з майбутнього часу",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody ProjectCreateRequest request) {
        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setCreatedDate(request.getCreatedDate());

        Project savedProject = projectService.saveProject(project);
        return ResponseEntity.ok(convertToResponse(savedProject));
    }

    @GetMapping
    @Operation(summary = "Отримати список усіх проєктів", description = "Повертає масив усіх наявних проєктів у системі.")
    @ApiResponse(responseCode = "200", description = "Список проєктів успішно отримано")
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {
        List<ProjectResponse> responses = projectService.getAllProjects().stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Отримати проєкт за ID", description = "Повертає повну інформацію про проєкт на основі його унікального ідентифікатора.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Проєкт успішно знайдено",
                    content = @Content(schema = @Schema(implementation = ProjectResponse.class))),
            @ApiResponse(responseCode = "404", description = "Проєкт із вказаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long id) {
        Project project = projectService.getProjectById(id);
        if (project == null) {
            throw new ResourceNotFoundException("Project with ID " + id + " not found");
        }
        return ResponseEntity.ok(convertToResponse(project));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Оновити існуючий проєкт", description = "Дозволяє повністю змінити назву, опис або дату створення проєкту за його ID. Нова дата також проходить валідацію на майбутній час.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Дані проєкту успішно оновлено",
                    content = @Content(schema = @Schema(implementation = ProjectResponse.class))),
            @ApiResponse(responseCode = "400", description = "Невалідні вхідні дані запиту або дата у майбутньому",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Проєкт за вказаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<ProjectResponse> updateProject(@PathVariable Long id, @Valid @RequestBody ProjectUpdateRequest request) {
        Project project = projectService.getProjectById(id);
        if (project == null) {
            throw new ResourceNotFoundException("Project with ID " + id + " not found");
        }

        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setCreatedDate(request.getCreatedDate());

        Project updatedProject = projectService.saveProject(project);
        return ResponseEntity.ok(convertToResponse(updatedProject));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити проєкт за ID", description = "Повністю видаляє проєкт із бази даних за його первинним ключем.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Проєкт успішно видалено (тіло відповіді порожнє)"),
            @ApiResponse(responseCode = "404", description = "Проєкт за вказаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        Project project = projectService.getProjectById(id);
        if (project == null) {
            throw new ResourceNotFoundException("Project with ID " + id + " not found");
        }
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/tasks")
    @Operation(summary = "Отримати список завдань проєкту", description = "Повертає перелік усіх завдань, які закріплені за цим проєктом.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список завдань проєкту успішно отримано"),
            @ApiResponse(responseCode = "404", description = "Проєкт за вказаним ID не знайдено",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<List<Task>> getProjectTasks(@PathVariable Long id) {
        Project project = projectService.getProjectById(id);
        if (project == null) {
            throw new ResourceNotFoundException("Project with ID " + id + " not found");
        }
        return ResponseEntity.ok(taskService.getTasksByProjectId(id));
    }

    private ProjectResponse convertToResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setId(project.getId());
        response.setName(project.getName());
        response.setDescription(project.getDescription());
        response.setCreatedDate(project.getCreatedDate());
        return response;
    }
}