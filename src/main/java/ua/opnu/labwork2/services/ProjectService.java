package ua.opnu.labwork2.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ua.opnu.labwork2.Project;
import ua.opnu.labwork2.exceptions.BadRequestException;
import ua.opnu.labwork2.exceptions.ConflictOperationException;
import ua.opnu.labwork2.exceptions.ResourceNotFoundException;
import ua.opnu.labwork2.repositories.ProjectRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {
    private final ProjectRepository projectRepository;

    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    public Project getProjectById(Long id) {
        return projectRepository.findById(id).orElse(null);
    }

    public Project saveProject(Project project) {
        // п'яте бізнес правило: дата створення проекта не повина бути в далекому майбутньому
        if (project.getCreatedDate() != null && project.getCreatedDate().isAfter(LocalDate.now())) {
            throw new BadRequestException("Project creation date cannot be in the future");
        }
        return projectRepository.save(project);
    }

    public void deleteProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project with ID " + id + " not found"));

        // друге бізнес правило: неможна видалити проект с задачами
        if (project.getTasks() != null && !project.getTasks().isEmpty()) {
            throw new ConflictOperationException("Cannot delete project because it contains active tasks");
        }

        projectRepository.deleteById(id);
    }
}