package pl.uwb.taskhub.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import pl.uwb.taskhub.dto.RegisterForm;
import pl.uwb.taskhub.service.UserService;

import java.time.LocalDate;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        model.addAttribute("today", LocalDate.now());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerForm") RegisterForm form,
                           BindingResult bindingResult,
                           Model model) {
        if (userService.usernameExists(form.getUsername())) {
            bindingResult.rejectValue("username", "username.exists", "Taki login jest już zajęty");
        }
        if (userService.emailExists(form.getEmail())) {
            bindingResult.rejectValue("email", "email.exists", "Taki email jest już używany");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("today", LocalDate.now());
            return "register";
        }
        userService.register(form);
        return "redirect:/login?registered";
    }
}
