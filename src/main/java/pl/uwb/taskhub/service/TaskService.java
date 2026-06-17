package pl.uwb.taskhub.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.uwb.taskhub.model.Project;
import pl.uwb.taskhub.model.TaskItem;
import pl.uwb.taskhub.model.TaskNote;
import pl.uwb.taskhub.repository.TaskNoteRepository;
import pl.uwb.taskhub.repository.TaskRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskNoteRepository noteRepository;
    private final ProjectService projectService;

    public TaskService(TaskRepository taskRepository, TaskNoteRepository noteRepository, ProjectService projectService) {
        this.taskRepository = taskRepository;
        this.noteRepository = noteRepository;
        this.projectService = projectService;
    }

    @Transactional(readOnly = true)
    public TaskItem findTask(Long id, String username) {
        TaskItem task = taskRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Nie znaleziono zadania"));
        projectService.findVisibleById(task.getProject().getId(), username);
        return task;
    }

    @Transactional(readOnly = true)
    public TaskNote findNote(Long id, String username) {
        TaskNote note = noteRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Nie znaleziono notatki zadania"));
        findTask(note.getTask().getId(), username);
        return note;
    }

    @Transactional(readOnly = true)
    public List<TaskItem> findTasks(Long projectId, String username) {
        projectService.findVisibleById(projectId, username);
        return taskRepository.findByProjectIdOrderByDeadlineAsc(projectId);
    }

    @Transactional
    public TaskItem saveTask(Long projectId, TaskItem formTask, String username) {
        Project project = projectService.findVisibleById(projectId, username);
        if (!projectService.canEdit(project, username)) {
            throw new EntityNotFoundException("Zadania może edytować właściciel projektu albo administrator");
        }
        if (formTask.getId() == null) {
            formTask.setProject(project);
            return taskRepository.save(formTask);
        }
        TaskItem existing = findTask(formTask.getId(), username);
        existing.setTitle(formTask.getTitle());
        existing.setDescription(formTask.getDescription());
        existing.setDeadline(formTask.getDeadline());
        existing.setEstimatedHours(formTask.getEstimatedHours());
        existing.setStatus(formTask.getStatus());
        return taskRepository.save(existing);
    }

    @Transactional
    public void deleteTask(Long id, String username) {
        TaskItem task = findTask(id, username);
        Project project = task.getProject();
        if (!projectService.canEdit(project, username)) {
            throw new EntityNotFoundException("Zadanie może usunąć właściciel projektu albo administrator");
        }
        taskRepository.delete(task);
    }

    @Transactional
    public TaskNote saveNote(Long taskId, TaskNote formNote, String username) {
        TaskItem task = findTask(taskId, username);
        if (formNote.getId() == null) {
            formNote.setTask(task);
            formNote.setCreatedAt(LocalDateTime.now());
            return noteRepository.save(formNote);
        }
        TaskNote existing = findNote(formNote.getId(), username);
        existing.setContent(formNote.getContent());
        return noteRepository.save(existing);
    }

    @Transactional
    public void deleteNote(Long id, String username) {
        noteRepository.delete(findNote(id, username));
    }
}
