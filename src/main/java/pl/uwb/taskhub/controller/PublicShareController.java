package pl.uwb.taskhub.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import pl.uwb.taskhub.service.ProjectService;

@Controller
public class PublicShareController {

    private final ProjectService projectService;

    public PublicShareController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping("/share/projects/{token}")
    public String project(@PathVariable String token, Model model) {
        model.addAttribute("project", projectService.findPublicByToken(token));
        return "share/project";
    }
}
