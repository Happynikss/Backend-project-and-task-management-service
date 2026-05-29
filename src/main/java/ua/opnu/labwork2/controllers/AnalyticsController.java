package ua.opnu.labwork2.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.opnu.labwork2.services.ProjectService;
import ua.opnu.labwork2.services.TaskService;

@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final ProjectService projectService;
    private final TaskService taskService;

    @GetMapping("/projects/count")
    public ResponseEntity<String> getProjectsCount() {
        long count = projectService.getAllProjects().size();
        return ResponseEntity.ok("Total projects: " + count);
    }

    @GetMapping("/tasks/count")
    public ResponseEntity<String> getTasksCount() {
        long count = taskService.getAllTasks().size();
        return ResponseEntity.ok("Total tasks: " + count);
    }

    @GetMapping("/tasks/active")
    public ResponseEntity<String> getActiveTasks() {
        long count = taskService.getAllTasks().stream()
                .filter(t -> "ACTIVE".equalsIgnoreCase(t.getStatus()))
                .count();
        return ResponseEntity.ok("Active tasks: " + count);
    }

    @GetMapping("/tasks/completed")
    public ResponseEntity<String> getCompletedTasks() {
        long count = taskService.getAllTasks().stream()
                .filter(t -> "COMPLETED".equalsIgnoreCase(t.getStatus()))
                .count();
        return ResponseEntity.ok("Completed tasks: " + count);
    }

    @GetMapping("/tasks/by-priority")
    public ResponseEntity<String> getTasksByPriority() {
        return ResponseEntity.ok("Tasks by priority analysis OK");
    }
}