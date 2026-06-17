package pl.uwb.taskhub.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.uwb.taskhub.model.TaskItem;
import pl.uwb.taskhub.service.TaskService;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TaskRestController {

    private final TaskService taskService;

    public TaskRestController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/projects/{projectId}/tasks")
    public List<TaskItem> all(@PathVariable Long projectId, Principal principal) {
        return taskService.findTasks(projectId, principal.getName());
    }

    @GetMapping("/tasks/{id}")
    public TaskItem one(@PathVariable Long id, Principal principal) {
        return taskService.findTask(id, principal.getName());
    }

    @PostMapping("/projects/{projectId}/tasks")
    public ResponseEntity<?> create(@PathVariable Long projectId, @Valid @RequestBody TaskItem task, BindingResult bindingResult, Principal principal) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errors(bindingResult));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.saveTask(projectId, task, principal.getName()));
    }

    @PutMapping("/tasks/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody TaskItem task, BindingResult bindingResult, Principal principal) {
        TaskItem existing = taskService.findTask(id, principal.getName());
        task.setId(id);
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errors(bindingResult));
        }
        return ResponseEntity.ok(taskService.saveTask(existing.getProject().getId(), task, principal.getName()));
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Principal principal) {
        taskService.deleteTask(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    private Map<String, String> errors(BindingResult bindingResult) {
        Map<String, String> errors = new LinkedHashMap<>();
        bindingResult.getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        bindingResult.getGlobalErrors().forEach(error -> errors.put(error.getObjectName(), error.getDefaultMessage()));
        return errors;
    }
}
