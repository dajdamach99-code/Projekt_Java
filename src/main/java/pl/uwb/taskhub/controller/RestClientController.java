package pl.uwb.taskhub.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pl.uwb.taskhub.service.ProjectRestClientService;

@Controller
public class RestClientController {

    private final ProjectRestClientService restClientService;

    public RestClientController(ProjectRestClientService restClientService) {
        this.restClientService = restClientService;
    }

    @GetMapping("/rest-client/projects")
    public String form() {
        return "rest/client";
    }

    @PostMapping("/rest-client/projects")
    public String fetch(@RequestParam String username, @RequestParam String password, Model model) {
        try {
            model.addAttribute("projects", restClientService.fetchProjects(username, password));
        } catch (RuntimeException exception) {
            model.addAttribute("errorMessage", "Nie udało się pobrać danych z REST: " + exception.getMessage());
        }
        return "rest/client";
    }
}
