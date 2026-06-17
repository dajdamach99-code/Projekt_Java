package pl.uwb.taskhub.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.uwb.taskhub.model.AppUser;
import pl.uwb.taskhub.model.Project;
import pl.uwb.taskhub.model.ProjectStatus;
import pl.uwb.taskhub.model.Role;
import pl.uwb.taskhub.repository.ProjectRepository;
import pl.uwb.taskhub.repository.UserRepository;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<Project> findVisibleForUser(String username) {
        AppUser user = getUser(username);
        if (user.getRole() == Role.ROLE_ADMIN) {
            return projectRepository.findAll();
        }
        return projectRepository.findVisibleForUser(username);
    }

    @Transactional(readOnly = true)
    public List<Project> findVisibleForUser(String username, String sort, String direction, ProjectStatus status, String dateFilter) {
        List<Project> projects = findVisibleForUser(username);
        LocalDate today = LocalDate.now();
        return projects.stream()
                .filter(project -> status == null || project.getStatus() == status)
                .filter(project -> filterByDate(project, dateFilter, today))
                .sorted(comparator(sort, direction))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Project> findAvailableToJoin(String username) {
        AppUser user = getUser(username);
        if (user.getRole() == Role.ROLE_ADMIN) {
            return List.of();
        }
        return projectRepository.findAvailableToJoin(username);
    }

    @Transactional(readOnly = true)
    public List<ProjectStatus> statusOptionsByPopularity(String username) {
        Map<ProjectStatus, Long> counts = findVisibleForUser(username).stream()
                .collect(Collectors.groupingBy(Project::getStatus, Collectors.counting()));
        return Arrays.stream(ProjectStatus.values())
                .sorted(Comparator.comparing((ProjectStatus status) -> counts.getOrDefault(status, 0L)).reversed().thenComparing(Enum::name))
                .toList();
    }

    @Transactional(readOnly = true)
    public Project findVisibleById(Long id, String username) {
        AppUser user = getUser(username);
        if (user.getRole() == Role.ROLE_ADMIN) {
            return projectRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Nie znaleziono projektu"));
        }
        return projectRepository.findVisibleById(id, username).orElseThrow(() -> new EntityNotFoundException("Nie znaleziono projektu lub nie masz dostępu"));
    }

    @Transactional(readOnly = true)
    public Project findPublicByToken(String token) {
        return projectRepository.findByShareTokenAndPublicSharedTrue(token).orElseThrow(() -> new EntityNotFoundException("Nie znaleziono publicznego projektu"));
    }

    @Transactional
    public Project save(Project formProject, String username) {
        AppUser owner = getUser(username);
        if (formProject.getId() == null) {
            formProject.setOwner(owner);
            return projectRepository.save(formProject);
        }
        Project existing = findEditableById(formProject.getId(), username);
        existing.setName(formProject.getName());
        existing.setDescription(formProject.getDescription());
        existing.setStartDate(formProject.getStartDate());
        existing.setDeadline(formProject.getDeadline());
        existing.setPriority(formProject.getPriority());
        existing.setEstimatedHours(formProject.getEstimatedHours());
        existing.setStatus(formProject.getStatus());
        existing.setRepositoryUrl(formProject.getRepositoryUrl());
        existing.setContactEmail(formProject.getContactEmail());
        return projectRepository.save(existing);
    }

    @Transactional
    public void joinProject(Long id, String username) {
        AppUser user = getUser(username);
        Project project = projectRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Nie znaleziono projektu"));
        if (project.getOwner() != null && project.getOwner().getUsername().equals(username)) {
            return;
        }
        if (project.getMembers().stream().noneMatch(member -> member.getUsername().equals(username))) {
            project.getMembers().add(user);
            projectRepository.save(project);
        }
    }

    @Transactional
    public void shareWithUser(Long id, String username, String targetUsername) {
        Project project = findEditableById(id, username);
        AppUser target = getUser(targetUsername);
        if (project.getOwner() != null && project.getOwner().getUsername().equals(targetUsername)) {
            return;
        }
        if (project.getMembers().stream().noneMatch(member -> member.getUsername().equals(targetUsername))) {
            project.getMembers().add(target);
            projectRepository.save(project);
        }
    }

    @Transactional
    public Project enablePublicLink(Long id, String username) {
        Project project = findEditableById(id, username);
        project.setPublicShared(true);
        if (project.getShareToken() == null || project.getShareToken().isBlank()) {
            project.setShareToken(UUID.randomUUID().toString());
        }
        return projectRepository.save(project);
    }

    @Transactional
    public void disablePublicLink(Long id, String username) {
        Project project = findEditableById(id, username);
        project.setPublicShared(false);
        projectRepository.save(project);
    }

    @Transactional
    public void leaveProject(Long id, String username) {
        Project project = findVisibleById(id, username);
        project.getMembers().removeIf(member -> member.getUsername().equals(username));
        projectRepository.save(project);
    }

    @Transactional
    public void delete(Long id, String username) {
        projectRepository.delete(findEditableById(id, username));
    }

    @Transactional(readOnly = true)
    public boolean canEdit(Project project, String username) {
        AppUser user = getUser(username);
        return user.getRole() == Role.ROLE_ADMIN || (project.getOwner() != null && project.getOwner().getUsername().equals(username));
    }

    private boolean filterByDate(Project project, String dateFilter, LocalDate today) {
        if (dateFilter == null || dateFilter.isBlank() || "all".equals(dateFilter)) {
            return true;
        }
        if ("today".equals(dateFilter)) {
            return project.getDeadline() != null && project.getDeadline().isEqual(today);
        }
        if ("week".equals(dateFilter)) {
            return project.getDeadline() != null && !project.getDeadline().isBefore(today) && !project.getDeadline().isAfter(today.plusDays(7));
        }
        if ("future".equals(dateFilter)) {
            return project.getDeadline() != null && !project.getDeadline().isBefore(today);
        }
        return true;
    }

    private Comparator<Project> comparator(String sort, String direction) {
        boolean desc = "desc".equalsIgnoreCase(direction);
        Comparator<Project> comparator = switch (sort == null ? "deadline" : sort) {
            case "name" -> Comparator.comparing(Project::getName, Comparator.nullsLast(String::compareToIgnoreCase));
            case "priority" -> Comparator.comparing(Project::getPriority, Comparator.nullsLast(Integer::compareTo));
            case "status" -> Comparator.comparing(project -> project.getStatus().getLabel(), Comparator.nullsLast(String::compareToIgnoreCase));
            default -> Comparator.comparing(Project::getDeadline, Comparator.nullsLast(LocalDate::compareTo));
        };
        return desc ? comparator.reversed() : comparator;
    }

    private Project findEditableById(Long id, String username) {
        AppUser user = getUser(username);
        if (user.getRole() == Role.ROLE_ADMIN) {
            return projectRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Nie znaleziono projektu"));
        }
        return projectRepository.findByIdAndOwnerUsername(id, username).orElseThrow(() -> new EntityNotFoundException("Projekt może edytować tylko właściciel albo administrator"));
    }

    private AppUser getUser(String username) {
        return userRepository.findByUsername(username).orElseThrow(() -> new EntityNotFoundException("Nie znaleziono użytkownika: " + username));
    }
}
