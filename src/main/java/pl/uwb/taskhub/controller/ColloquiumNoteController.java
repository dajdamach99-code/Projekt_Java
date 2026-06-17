package pl.uwb.taskhub.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.uwb.taskhub.model.ColloquiumNote;
import pl.uwb.taskhub.service.ColloquiumNoteService;

import java.security.Principal;
import java.time.LocalDate;

@Controller
@RequestMapping("/notes")
public class ColloquiumNoteController {

    private final ColloquiumNoteService noteService;

    public ColloquiumNoteController(ColloquiumNoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public String list(Model model, Principal principal) {
        model.addAttribute("notes", noteService.findForUser(principal.getName()));
        return "notes/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        ColloquiumNote note = new ColloquiumNote();
        note.setNoteDate(LocalDate.now());
        model.addAttribute("note", note);
        model.addAttribute("today", LocalDate.now());
        return "notes/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("note") ColloquiumNote note,
                         BindingResult bindingResult,
                         Model model,
                         Principal principal,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("today", LocalDate.now());
            return "notes/form";
        }
        noteService.save(note, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Notatka została dodana");
        return "redirect:/notes";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model, Principal principal) {
        model.addAttribute("note", noteService.findById(id, principal.getName()));
        return "notes/details";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, Principal principal) {
        model.addAttribute("note", noteService.findById(id, principal.getName()));
        model.addAttribute("today", LocalDate.now());
        return "notes/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("note") ColloquiumNote note,
                         BindingResult bindingResult,
                         Model model,
                         Principal principal,
                         RedirectAttributes redirectAttributes) {
        note.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("today", LocalDate.now());
            return "notes/form";
        }
        noteService.save(note, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Notatka została zaktualizowana");
        return "redirect:/notes/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         Principal principal,
                         RedirectAttributes redirectAttributes) {
        noteService.delete(id, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Notatka została usunięta");
        return "redirect:/notes";
    }
}
