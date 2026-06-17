package pl.uwb.taskhub.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.uwb.taskhub.dto.ProfileForm;
import pl.uwb.taskhub.service.UserService;

import java.security.Principal;
import java.time.LocalDate;

@Controller
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public String profile(Model model, Principal principal) {
        model.addAttribute("user", userService.findByUsername(principal.getName()));
        return "profile/details";
    }

    @GetMapping("/profile/edit")
    public String editProfile(Model model, Principal principal) {
        model.addAttribute("profileForm", userService.buildProfileForm(principal.getName()));
        model.addAttribute("today", LocalDate.now());
        return "profile/form";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("profileForm") ProfileForm form,
                                BindingResult bindingResult,
                                Model model,
                                Principal principal,
                                RedirectAttributes redirectAttributes) {
        if (userService.emailExistsForOtherUser(form.getEmail(), principal.getName())) {
            bindingResult.rejectValue("email", "email.exists", "Taki email jest już używany przez innego użytkownika");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("today", LocalDate.now());
            return "profile/form";
        }
        userService.updateProfile(principal.getName(), form);
        redirectAttributes.addFlashAttribute("successMessage", "Profil został zaktualizowany");
        return "redirect:/profile";
    }
}
