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
import pl.uwb.taskhub.model.Project;
import pl.uwb.taskhub.service.ProjectService;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/projects")
public class ProjectRestController {

    private final ProjectService projectService;

    public ProjectRestController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public List<Project> all(Principal principal) {
        return projectService.findVisibleForUser(principal.getName());
    }

    @GetMapping("/{id}")
    public Project one(@PathVariable Long id, Principal principal) {
        return projectService.findVisibleById(id, principal.getName());
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Project project,
                                    BindingResult bindingResult,
                                    Principal principal) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errors(bindingResult));
        }
        Project saved = projectService.save(project, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id,
                                    @Valid @RequestBody Project project,
                                    BindingResult bindingResult,
                                    Principal principal) {
        project.setId(id);
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errors(bindingResult));
        }
        return ResponseEntity.ok(projectService.save(project, principal.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Principal principal) {
        projectService.delete(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    private Map<String, String> errors(BindingResult bindingResult) {
        Map<String, String> errors = new LinkedHashMap<>();
        bindingResult.getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        bindingResult.getGlobalErrors().forEach(error -> errors.put(error.getObjectName(), error.getDefaultMessage()));
        return errors;
    }
}
