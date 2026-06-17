package pl.uwb.taskhub.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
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
import pl.uwb.taskhub.validation.ValidProjectDates;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projects")
@ValidProjectDates
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nazwa projektu jest wymagana")
    @Size(min = 3, max = 60, message = "Nazwa projektu musi mieć od 3 do 60 znaków")
    @Column(nullable = false, length = 60)
    private String name;

    @NotBlank(message = "Opis projektu jest wymagany")
    @Size(min = 10, max = 500, message = "Opis musi mieć od 10 do 500 znaków")
    @Column(nullable = false, length = 500)
    private String description;

    @NotNull(message = "Data rozpoczęcia jest wymagana")
    @FutureOrPresent(message = "Data rozpoczęcia nie może być z przeszłości")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate startDate = LocalDate.now();

    @NotNull(message = "Termin zakończenia jest wymagany")
    @FutureOrPresent(message = "Termin zakończenia nie może być z przeszłości")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate deadline;

    @NotNull(message = "Priorytet jest wymagany")
    @Min(value = 1, message = "Priorytet musi być minimum 1")
    @Max(value = 5, message = "Priorytet może być maksymalnie 5")
    @Column(nullable = false)
    private Integer priority = 3;

    @NotNull(message = "Szacowany czas jest wymagany")
    @DecimalMin(value = "0.5", message = "Szacowany czas musi wynosić minimum 0.5 godziny")
    @DecimalMax(value = "500.0", message = "Szacowany czas może wynosić maksymalnie 500 godzin")
    @Column(nullable = false)
    private Double estimatedHours = 10.0;

    @NotNull(message = "Status jest wymagany")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProjectStatus status = ProjectStatus.PLANNED;

    @Pattern(regexp = "^(|https?://[\\w.-]+(:\\d+)?(/.*)?)$", message = "Link musi zaczynać się od http:// albo https://")
    @Column(length = 250)
    private String repositoryUrl;

    @NotBlank(message = "Email kontaktowy jest wymagany")
    @Email(message = "Podaj poprawny email kontaktowy")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", message = "Email musi mieć domenę z kropką, np. osoba@example.com")
    @Column(nullable = false, length = 120)
    private String contactEmail;

    @Column(length = 60, unique = true)
    private String shareToken;

    @Column(nullable = false)
    private boolean publicShared = false;

    @JsonIgnore
    @ManyToOne
    private AppUser owner;

    @JsonIgnore
    @ManyToMany
    @JoinTable(name = "project_members", joinColumns = @JoinColumn(name = "project_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
    private List<AppUser> members = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TaskItem> tasks = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public String getShareToken() { return shareToken; }
    public void setShareToken(String shareToken) { this.shareToken = shareToken; }
    public boolean isPublicShared() { return publicShared; }
    public void setPublicShared(boolean publicShared) { this.publicShared = publicShared; }
    public AppUser getOwner() { return owner; }
    public void setOwner(AppUser owner) { this.owner = owner; }
    public List<AppUser> getMembers() { return members; }
    public void setMembers(List<AppUser> members) { this.members = members; }
    public List<TaskItem> getTasks() { return tasks; }
    public void setTasks(List<TaskItem> tasks) { this.tasks = tasks; }
}
