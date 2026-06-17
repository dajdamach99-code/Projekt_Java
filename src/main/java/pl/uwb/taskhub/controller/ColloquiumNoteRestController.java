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
import pl.uwb.taskhub.model.ColloquiumNote;
import pl.uwb.taskhub.service.ColloquiumNoteService;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notes")
public class ColloquiumNoteRestController {

    private final ColloquiumNoteService noteService;

    public ColloquiumNoteRestController(ColloquiumNoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public List<ColloquiumNote> all(Principal principal) {
        return noteService.findForUser(principal.getName());
    }

    @GetMapping("/{id}")
    public ColloquiumNote one(@PathVariable Long id, Principal principal) {
        return noteService.findById(id, principal.getName());
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody ColloquiumNote note, BindingResult bindingResult, Principal principal) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errors(bindingResult));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(noteService.save(note, principal.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody ColloquiumNote note, BindingResult bindingResult, Principal principal) {
        note.setId(id);
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(errors(bindingResult));
        }
        return ResponseEntity.ok(noteService.save(note, principal.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Principal principal) {
        noteService.delete(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    private Map<String, String> errors(BindingResult bindingResult) {
        Map<String, String> errors = new LinkedHashMap<>();
        bindingResult.getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        bindingResult.getGlobalErrors().forEach(error -> errors.put(error.getObjectName(), error.getDefaultMessage()));
        return errors;
    }
}
