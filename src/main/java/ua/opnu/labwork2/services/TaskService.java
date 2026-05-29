package ua.opnu.labwork2.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ua.opnu.labwork2.Task;
import ua.opnu.labwork2.exceptions.BadRequestException;
import ua.opnu.labwork2.repositories.TaskRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id).orElse(null);
    }

    public Task saveTask(Task task) {
        // четверте бізнес правило: неможна завершити задачу без виконавця
        if (task.getStatus() != null && task.getStatus().equalsIgnoreCase("DONE")) {
            if (task.getUsers() == null || task.getUsers().isEmpty()) {
                throw new BadRequestException("Cannot set task status to DONE because no users are assigned to it");
            }
        }
        return taskRepository.save(task);
    }

    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }

    public List<Task> getTasksByProjectId(Long projectId) {
        return taskRepository.findByProjectId(projectId);
    }
}