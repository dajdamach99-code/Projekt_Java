package pl.uwb.taskhub.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.uwb.taskhub.model.AppUser;
import pl.uwb.taskhub.model.ColloquiumNote;
import pl.uwb.taskhub.model.Project;
import pl.uwb.taskhub.model.ProjectStatus;
import pl.uwb.taskhub.model.Role;
import pl.uwb.taskhub.model.TaskItem;
import pl.uwb.taskhub.model.TaskNote;
import pl.uwb.taskhub.model.TaskStatus;
import pl.uwb.taskhub.repository.ColloquiumNoteRepository;
import pl.uwb.taskhub.repository.ProjectRepository;
import pl.uwb.taskhub.repository.UserRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDemoData(UserRepository userRepository, ProjectRepository projectRepository, ColloquiumNoteRepository noteRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            AppUser admin = userRepository.findByUsername("admin").orElseGet(AppUser::new);
            if (admin.getId() == null) {
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
            }
            admin.setRole(Role.ROLE_ADMIN);
            admin.setEmail("admin@example.com");
            admin.setFirstName("Admin");
            admin.setLastName("Systemowy");
            admin.setBirthDate(LocalDate.of(1999, 1, 1));
            admin.setStudentIndex("000001");
            admin.setExerciseGroup(1);
            admin.setPsGroup(1);
            userRepository.save(admin);

            AppUser user = userRepository.findByUsername("user").orElseGet(AppUser::new);
            if (user.getId() == null) {
                user.setUsername("user");
                user.setPassword(passwordEncoder.encode("user123"));
            }
            user.setRole(Role.ROLE_USER);
            user.setEmail("user@example.com");
            user.setFirstName("Jan");
            user.setLastName("Kowalski");
            user.setBirthDate(LocalDate.of(2001, 5, 15));
            user.setStudentIndex("114708");
            user.setExerciseGroup(7);
            user.setPsGroup(7);
            userRepository.save(user);

            AppUser ania = userRepository.findByUsername("ania").orElseGet(AppUser::new);
            if (ania.getId() == null) {
                ania.setUsername("ania");
                ania.setPassword(passwordEncoder.encode("ania123"));
            }
            ania.setRole(Role.ROLE_USER);
            ania.setEmail("ania@example.com");
            ania.setFirstName("Anna");
            ania.setLastName("Nowak");
            ania.setBirthDate(LocalDate.of(2002, 3, 20));
            ania.setStudentIndex("114709");
            ania.setExerciseGroup(8);
            ania.setPsGroup(7);
            userRepository.save(ania);

            AppUser viewer = userRepository.findByUsername("viewer").orElseGet(AppUser::new);
            if (viewer.getId() == null) {
                viewer.setUsername("viewer");
                viewer.setPassword(passwordEncoder.encode("viewer123"));
            }
            viewer.setRole(Role.ROLE_VIEWER);
            viewer.setEmail("viewer@example.com");
            viewer.setFirstName("Wiktor");
            viewer.setLastName("Testowy");
            viewer.setBirthDate(LocalDate.of(2000, 8, 10));
            viewer.setStudentIndex("114710");
            viewer.setExerciseGroup(5);
            viewer.setPsGroup(5);
            userRepository.save(viewer);

            if (projectRepository.findByOwnerUsernameOrderByDeadlineAsc("user").isEmpty()) {
                Project project = new Project();
                project.setName("Projekt zaliczeniowy WWW");
                project.setDescription("Aplikacja do zarządzania projektami studenckimi, zadaniami, notatkami i współpracą w zespole.");
                project.setStartDate(LocalDate.now());
                project.setDeadline(LocalDate.now().plusDays(14));
                project.setPriority(3);
                project.setEstimatedHours(32.5);
                project.setStatus(ProjectStatus.IN_PROGRESS);
                project.setRepositoryUrl("https://github.com/example/taskhub");
                project.setContactEmail("user@example.com");
                project.setOwner(user);
                project.getMembers().add(ania);
                project.setPublicShared(true);
                project.setShareToken("demo-public-project");

                TaskItem task = new TaskItem();
                task.setTitle("Przygotować CRUD projektu");
                task.setDescription("Lista, formularz, edycja, usuwanie oraz szczegóły projektu.");
                task.setDeadline(LocalDate.now().plusDays(5));
                task.setEstimatedHours(6.0);
                task.setStatus(TaskStatus.IN_PROGRESS);
                task.setProject(project);
                project.getTasks().add(task);

                TaskNote note = new TaskNote();
                note.setContent("Dodać walidację, sortowanie i publiczny link do prezentacji.");
                note.setCreatedAt(LocalDateTime.now());
                note.setTask(task);
                task.getNotes().add(note);

                projectRepository.save(project);
            }

            if (projectRepository.findByOwnerUsernameOrderByDeadlineAsc("ania").isEmpty()) {
                Project project = new Project();
                project.setName("Prezentacja z baz danych");
                project.setDescription("Projekt pokazujący współdzielenie danych między użytkownikami oraz role w aplikacji.");
                project.setStartDate(LocalDate.now().plusDays(1));
                project.setDeadline(LocalDate.now().plusDays(21));
                project.setPriority(4);
                project.setEstimatedHours(18.0);
                project.setStatus(ProjectStatus.PLANNED);
                project.setRepositoryUrl("");
                project.setContactEmail("ania@example.com");
                project.setOwner(ania);
                projectRepository.save(project);
            }

            if (noteRepository.findByOwnerUsernameOrderByNoteDateAsc("user").isEmpty()) {
                ColloquiumNote note = new ColloquiumNote();
                note.setTitle("Powtórka: Spring MVC");
                note.setSubject("Programowanie aplikacji WWW w Javie");
                note.setContent("Kontroler obsługuje żądanie, model przekazuje dane do widoku, a Thymeleaf wyświetla formularz i błędy walidacji.");
                note.setNoteDate(LocalDate.now());
                note.setOwner(user);
                noteRepository.save(note);
            }
        };
    }
}
