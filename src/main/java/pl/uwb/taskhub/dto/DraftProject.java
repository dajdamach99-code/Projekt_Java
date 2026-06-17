package pl.uwb.taskhub.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import pl.uwb.taskhub.model.Project;
import pl.uwb.taskhub.model.ProjectStatus;

import java.io.Serializable;
import java.time.LocalDate;

public class DraftProject implements Serializable {

    @NotBlank(message = "Nazwa projektu jest wymagana")
    @Size(min = 3, max = 60, message = "Nazwa projektu musi mieć od 3 do 60 znaków")
    private String name;

    @NotBlank(message = "Opis projektu jest wymagany")
    @Size(min = 10, max = 500, message = "Opis musi mieć od 10 do 500 znaków")
    private String description;

    @NotNull(message = "Data rozpoczęcia jest wymagana")
    @FutureOrPresent(message = "Data rozpoczęcia nie może być z przeszłości")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate = LocalDate.now();

    @NotNull(message = "Termin zakończenia jest wymagany")
    @FutureOrPresent(message = "Termin zakończenia nie może być z przeszłości")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate deadline = LocalDate.now().plusDays(7);

    @NotNull(message = "Priorytet jest wymagany")
    @Min(value = 1, message = "Priorytet musi być minimum 1")
    @Max(value = 5, message = "Priorytet może być maksymalnie 5")
    private Integer priority = 3;

    @NotNull(message = "Szacowany czas jest wymagany")
    @DecimalMin(value = "0.5", message = "Szacowany czas musi wynosić minimum 0.5 godziny")
    @DecimalMax(value = "500.0", message = "Szacowany czas może wynosić maksymalnie 500 godzin")
    private Double estimatedHours = 10.0;

    @NotNull(message = "Status jest wymagany")
    private ProjectStatus status = ProjectStatus.PLANNED;

    @Pattern(regexp = "^(|https?://[\\w.-]+(:\\d+)?(/.*)?)$", message = "Link musi zaczynać się od http:// albo https://")
    private String repositoryUrl;

    @NotBlank(message = "Email kontaktowy jest wymagany")
    @Email(message = "Podaj poprawny email kontaktowy")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", message = "Email musi mieć domenę z kropką, np. osoba@example.com")
    private String contactEmail;

    public Project toProject() {
        Project project = new Project();
        project.setName(name);
        project.setDescription(description);
        project.setStartDate(startDate);
        project.setDeadline(deadline);
        project.setPriority(priority);
        project.setEstimatedHours(estimatedHours);
        project.setStatus(status);
        project.setRepositoryUrl(repositoryUrl);
        project.setContactEmail(contactEmail);
        return project;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public Integer getPriority() { return priority; }
    public void setPriority(Integer priority) { this.priority = priority; }
    public Double getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(Double estimatedHours) { this.estimatedHours = estimatedHours; }
    public ProjectStatus getStatus() { return status; }
    public void setStatus(ProjectStatus status) { this.status = status; }
    public String getRepositoryUrl() { return repositoryUrl; }
    public void setRepositoryUrl(String repositoryUrl) { this.repositoryUrl = repositoryUrl; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
}
