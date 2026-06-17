package pl.uwb.taskhub.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.uwb.taskhub.dto.DraftProject;
import pl.uwb.taskhub.model.ProjectStatus;
import pl.uwb.taskhub.service.ProjectDraftFlushService;

import java.security.Principal;
import java.time.LocalDate;

@Controller
@RequestMapping("/draft-projects")
public class DraftProjectController {

    private final ProjectDraftFlushService draftService;

    public DraftProjectController(ProjectDraftFlushService draftService) {
        this.draftService = draftService;
    }

    @GetMapping
    public String list(Model model, HttpSession session) {
        model.addAttribute("drafts", draftService.drafts(session));
        return "drafts/list";
    }

    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("draft", new DraftProject());
        model.addAttribute("statuses", ProjectStatus.values());
        model.addAttribute("today", LocalDate.now());
        return "drafts/form";
    }

    @PostMapping
    public String add(@Valid @ModelAttribute("draft") DraftProject draft, BindingResult bindingResult, Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        if (draft.getDeadline() != null && draft.getStartDate() != null && draft.getDeadline().isBefore(draft.getStartDate())) {
            bindingResult.reject("dates.invalid", "Termin zakończenia nie może być wcześniejszy niż data rozpoczęcia");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("statuses", ProjectStatus.values());
            model.addAttribute("today", LocalDate.now());
            return "drafts/form";
        }
        draftService.add(session, draft);
        redirectAttributes.addFlashAttribute("successMessage", "Projekt zapisano w sesji. Do bazy trafi przy wylogowaniu.");
        return "redirect:/draft-projects";
    }

    @PostMapping("/remove")
    public String remove(@RequestParam int index, HttpSession session, RedirectAttributes redirectAttributes) {
        draftService.remove(session, index);
        redirectAttributes.addFlashAttribute("successMessage", "Roboczy projekt usunięto z sesji");
        return "redirect:/draft-projects";
    }

    @PostMapping("/flush")
    public String flush(HttpSession session, Principal principal, RedirectAttributes redirectAttributes) {
        int count = draftService.flush(session, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Zapisano do bazy projektów: " + count);
        return "redirect:/projects";
    }
}
