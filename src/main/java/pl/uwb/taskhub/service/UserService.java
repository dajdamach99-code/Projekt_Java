package pl.uwb.taskhub.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.uwb.taskhub.dto.ProfileForm;
import pl.uwb.taskhub.dto.RegisterForm;
import pl.uwb.taskhub.model.AppUser;
import pl.uwb.taskhub.model.Role;
import pl.uwb.taskhub.repository.UserRepository;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AppUser register(RegisterForm form) {
        AppUser user = new AppUser();
        user.setUsername(form.getUsername());
        user.setEmail(form.getEmail());
        user.setFirstName(form.getFirstName());
        user.setLastName(form.getLastName());
        user.setBirthDate(form.getBirthDate());
        user.setStudentIndex(form.getStudentIndex());
        user.setExerciseGroup(form.getExerciseGroup());
        user.setPsGroup(form.getPsGroup());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.ROLE_USER);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public AppUser findByUsername(String username) {
        return userRepository.findByUsername(username).orElseThrow(() -> new EntityNotFoundException("Nie znaleziono użytkownika: " + username));
    }

    @Transactional(readOnly = true)
    public List<AppUser> findAll() {
        return userRepository.findAllByOrderByUsernameAsc();
    }

    @Transactional(readOnly = true)
    public ProfileForm buildProfileForm(String username) {
        AppUser user = findByUsername(username);
        ProfileForm form = new ProfileForm();
        form.setEmail(user.getEmail());
        form.setFirstName(user.getFirstName());
        form.setLastName(user.getLastName());
        form.setBirthDate(user.getBirthDate());
        form.setStudentIndex(user.getStudentIndex());
        form.setExerciseGroup(user.getExerciseGroup());
        form.setPsGroup(user.getPsGroup());
        return form;
    }

    @Transactional
    public void updateProfile(String username, ProfileForm form) {
        AppUser user = findByUsername(username);
        user.setEmail(form.getEmail());
        user.setFirstName(form.getFirstName());
        user.setLastName(form.getLastName());
        user.setBirthDate(form.getBirthDate());
        user.setStudentIndex(form.getStudentIndex());
        user.setExerciseGroup(form.getExerciseGroup());
        user.setPsGroup(form.getPsGroup());
        userRepository.save(user);
    }

    @Transactional
    public void updateRole(Long userId, Role role) {
        AppUser user = userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException("Nie znaleziono użytkownika"));
        user.setRole(role);
        userRepository.save(user);
    }

    public boolean usernameExists(String username) { return userRepository.existsByUsername(username); }
    public boolean emailExists(String email) { return userRepository.existsByEmail(email); }

    public boolean emailExistsForOtherUser(String email, String username) {
        return userRepository.findByUsername(username).map(user -> userRepository.existsByEmail(email) && !email.equalsIgnoreCase(user.getEmail())).orElse(false);
    }
}
