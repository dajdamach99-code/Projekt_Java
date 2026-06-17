package pl.uwb.taskhub.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.uwb.taskhub.model.Project;
import pl.uwb.taskhub.model.ProjectStatus;
import pl.uwb.taskhub.service.ProjectService;

import java.security.Principal;
import java.time.LocalDate;

@Controller
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public String list(Model model,
                       Principal principal,
                       HttpServletResponse response,
                       @RequestParam(required = false) String sort,
                       @RequestParam(required = false) String direction,
                       @RequestParam(required = false) ProjectStatus status,
                       @RequestParam(required = false) String dateFilter,
                       @CookieValue(value = "taskhubSort", required = false) String savedSort,
                       @CookieValue(value = "taskhubDirection", required = false) String savedDirection,
                       @CookieValue(value = "taskhubDate", required = false) String savedDate) {
        String finalSort = valueOr(sort, savedSort, "deadline");
        String finalDirection = valueOr(direction, savedDirection, "asc");
        String finalDate = valueOr(dateFilter, savedDate, "all");
        saveCookie(response, "taskhubSort", finalSort);
        saveCookie(response, "taskhubDirection", finalDirection);
        saveCookie(response, "taskhubDate", finalDate);
        model.addAttribute("projects", projectService.findVisibleForUser(principal.getName(), finalSort, finalDirection, status, finalDate));
        model.addAttribute("availableProjects", projectService.findAvailableToJoin(principal.getName()));
        model.addAttribute("statusOptions", projectService.statusOptionsByPopularity(principal.getName()));
        model.addAttribute("currentUsername", principal.getName());
        model.addAttribute("sort", finalSort);
        model.addAttribute("direction", finalDirection);
        model.addAttribute("dateFilter", finalDate);
        model.addAttribute("selectedStatus", status);
        return "projects/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        Project project = new Project();
        project.setStartDate(LocalDate.now());
        project.setDeadline(LocalDate.now().plusDays(7));
        model.addAttribute("project", project);
        model.addAttribute("statuses", ProjectStatus.values());
        model.addAttribute("today", LocalDate.now());
        return "projects/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("project") Project project, BindingResult bindingResult, Model model, Principal principal, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("statuses", ProjectStatus.values());
            model.addAttribute("today", LocalDate.now());
            return "projects/form";
        }
        projectService.save(project, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Projekt został dodany");
        return "redirect:/projects";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model, Principal principal) {
        Project project = projectService.findVisibleById(id, principal.getName());
        model.addAttribute("project", project);
        model.addAttribute("currentUsername", principal.getName());
        model.addAttribute("canEdit", projectService.canEdit(project, principal.getName()));
        return "projects/details";
    }

    @PostMapping("/{id}/join")
    public String join(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        projectService.joinProject(id, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Dołączono do projektu");
        return "redirect:/projects/" + id;
    }

    @PostMapping("/{id}/share")
    public String share(@PathVariable Long id, @RequestParam String username, Principal principal, RedirectAttributes redirectAttributes) {
        projectService.shareWithUser(id, principal.getName(), username);
        redirectAttributes.addFlashAttribute("successMessage", "Projekt udostępniono użytkownikowi " + username);
        return "redirect:/projects/" + id;
    }

    @PostMapping("/{id}/public-link")
    public String publicLink(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        Project project = projectService.enablePublicLink(id, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Link publiczny jest aktywny: /share/projects/" + project.getShareToken());
        return "redirect:/projects/" + id;
    }

    @PostMapping("/{id}/public-link/disable")
    public String disablePublicLink(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        projectService.disablePublicLink(id, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Link publiczny został wyłączony");
        return "redirect:/projects/" + id;
    }

    @PostMapping("/{id}/leave")
    public String leave(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        projectService.leaveProject(id, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Opuszczono projekt");
        return "redirect:/projects";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, Principal principal) {
        model.addAttribute("project", projectService.findVisibleById(id, principal.getName()));
        model.addAttribute("statuses", ProjectStatus.values());
        model.addAttribute("today", LocalDate.now());
        return "projects/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("project") Project project, BindingResult bindingResult, Model model, Principal principal, RedirectAttributes redirectAttributes) {
        project.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("statuses", ProjectStatus.values());
            model.addAttribute("today", LocalDate.now());
            return "projects/form";
        }
        projectService.save(project, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Projekt został zaktualizowany");
        return "redirect:/projects/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        projectService.delete(id, principal.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Projekt został usunięty");
        return "redirect:/projects";
    }

    private String valueOr(String value, String cookie, String fallback) {
        if (value != null && !value.isBlank()) {
            return value;
        }
        if (cookie != null && !cookie.isBlank()) {
            return cookie;
        }
        return fallback;
    }

    private void saveCookie(HttpServletResponse response, String name, String value) {
        Cookie cookie = new Cookie(name, value);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 24 * 30);
        response.addCookie(cookie);
    }
}
