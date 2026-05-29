package ua.opnu.labwork2.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ua.opnu.labwork2.Task;
import ua.opnu.labwork2.User;
import ua.opnu.labwork2.services.TaskService;
import ua.opnu.labwork2.services.UserService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
public class SearchController {

    private final TaskService taskService;
    private final UserService userService;

    @GetMapping("/tasks")
    public ResponseEntity<List<Task>> searchTasks(@RequestParam String query) {
        List<Task> results = taskService.getAllTasks().stream()
                .filter(t -> t.getTitle().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(results);
    }

    @GetMapping("/tasks/advanced")
    public ResponseEntity<List<Task>> advancedSearch(@RequestParam String query, @RequestParam String status) {
        List<Task> results = taskService.getAllTasks().stream()
                .filter(t -> t.getTitle().toLowerCase().contains(query.toLowerCase())
                        && t.getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());
        return ResponseEntity.ok(results);
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> searchUsers(@RequestParam String query) {
        List<User> results = userService.getAllUsers().stream()
                .filter(u -> u.getUsername().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(results);
    }
}