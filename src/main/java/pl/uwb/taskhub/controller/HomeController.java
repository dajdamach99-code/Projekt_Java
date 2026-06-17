package pl.uwb.taskhub.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pl.uwb.taskhub.service.ColloquiumNoteService;

import java.security.Principal;

@Controller
public class HomeController {

    private final ColloquiumNoteService noteService;

    public HomeController(ColloquiumNoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        var reminders = noteService.findTodayForUser(principal.getName());
        if (reminders.isEmpty()) {
            return "redirect:/projects";
        }
        model.addAttribute("reminders", reminders);
        return "dashboard";
    }
}
