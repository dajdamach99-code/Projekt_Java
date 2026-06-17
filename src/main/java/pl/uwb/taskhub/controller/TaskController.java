package pl.uwb.taskhub.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.uwb.taskhub.model.TaskItem;
import pl.uwb.taskhub.model.TaskNote;
import pl.uwb.taskhub.model.TaskStatus;
import pl.uwb.taskhub.service.TaskService;

import java.security.Principal;
import java.time.LocalDate;

@Controller
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/projects/{projectId}/tasks/new")
    public String taskForm(@PathVariable Long projectId, Model model) {
        TaskItem task = new TaskItem();
        task.setDeadline(LocalDate.now().plusDays(3));
        model.addAttribute("task", task);
        model.addAttribute("projectId", projectId);
        model.addAttribute("statuses", TaskStatus.values());
        model.addAttribute("today", LocalDate.now());
        return "tasks/form";
    }

    @PostMapping("/projects/{projectId}/tasks")
    public String createTask(@PathVariable Long projectId, @Valid @ModelAttribute("task") TaskItem task, BindingResult bindingResult, Model model, Principal principal, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("projectId", projectId);
            model.addAttribute("statuses", TaskStatus.values());
            model.addAttribute("today", LocalDate.now());
            return "tasks/form";
        }
        taskService.saveTask(projectId, task, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Zadanie zostało dodane");
        return "redirect:/projects/" + projectId;
    }

    @GetMapping("/tasks/{taskId}/edit")
    public String editTask(@PathVariable Long taskId, Model model, Principal principal) {
        TaskItem task = taskService.findTask(taskId, principal.getName());
        model.addAttribute("task", task);
        model.addAttribute("projectId", task.getProject().getId());
        model.addAttribute("statuses", TaskStatus.values());
        model.addAttribute("today", LocalDate.now());
        return "tasks/form";
    }

    @PostMapping("/tasks/{taskId}")
    public String updateTask(@PathVariable Long taskId, @Valid @ModelAttribute("task") TaskItem task, BindingResult bindingResult, Model model, Principal principal, RedirectAttributes redirectAttributes) {
        TaskItem existing = taskService.findTask(taskId, principal.getName());
        task.setId(taskId);
        Long projectId = existing.getProject().getId();
        if (bindingResult.hasErrors()) {
            model.addAttribute("projectId", projectId);
            model.addAttribute("statuses", TaskStatus.values());
            model.addAttribute("today", LocalDate.now());
            return "tasks/form";
        }
        taskService.saveTask(projectId, task, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Zadanie zostało zaktualizowane");
        return "redirect:/projects/" + projectId;
    }

    @PostMapping("/tasks/{taskId}/delete")
    public String deleteTask(@PathVariable Long taskId, Principal principal, RedirectAttributes redirectAttributes) {
        TaskItem task = taskService.findTask(taskId, principal.getName());
        Long projectId = task.getProject().getId();
        taskService.deleteTask(taskId, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Zadanie zostało usunięte");
        return "redirect:/projects/" + projectId;
    }

    @GetMapping("/tasks/{taskId}/notes/new")
    public String noteForm(@PathVariable Long taskId, Model model) {
        model.addAttribute("note", new TaskNote());
        model.addAttribute("taskId", taskId);
        return "tasknotes/form";
    }

    @PostMapping("/tasks/{taskId}/notes")
    public String createNote(@PathVariable Long taskId, @Valid @ModelAttribute("note") TaskNote note, BindingResult bindingResult, Model model, Principal principal, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("taskId", taskId);
            return "tasknotes/form";
        }
        TaskItem task = taskService.findTask(taskId, principal.getName());
        taskService.saveNote(taskId, note, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Notatka zadania została dodana");
        return "redirect:/projects/" + task.getProject().getId();
    }

    @GetMapping("/task-notes/{noteId}/edit")
    public String editNote(@PathVariable Long noteId, Model model, Principal principal) {
        TaskNote note = taskService.findNote(noteId, principal.getName());
        model.addAttribute("note", note);
        model.addAttribute("taskId", note.getTask().getId());
        return "tasknotes/form";
    }

    @PostMapping("/task-notes/{noteId}")
    public String updateNote(@PathVariable Long noteId, @Valid @ModelAttribute("note") TaskNote note, BindingResult bindingResult, Model model, Principal principal, RedirectAttributes redirectAttributes) {
        TaskNote existing = taskService.findNote(noteId, principal.getName());
        Long taskId = existing.getTask().getId();
        Long projectId = existing.getTask().getProject().getId();
        note.setId(noteId);
        if (bindingResult.hasErrors()) {
            model.addAttribute("taskId", taskId);
            return "tasknotes/form";
        }
        taskService.saveNote(taskId, note, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Notatka zadania została zaktualizowana");
        return "redirect:/projects/" + projectId;
    }

    @PostMapping("/task-notes/{noteId}/delete")
    public String deleteNote(@PathVariable Long noteId, Principal principal, RedirectAttributes redirectAttributes) {
        TaskNote note = taskService.findNote(noteId, principal.getName());
        Long projectId = note.getTask().getProject().getId();
        taskService.deleteNote(noteId, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Notatka zadania została usunięta");
        return "redirect:/projects/" + projectId;
    }
}
