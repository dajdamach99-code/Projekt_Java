package pl.uwb.taskhub.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "app_users")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Login jest wymagany")
    @Size(min = 3, max = 30, message = "Login musi mieć od 3 do 30 znaków")
    @Pattern(regexp = "^[a-z]+$", message = "Login może zawierać tylko małe litery bez spacji i cyfr")
    @Column(nullable = false, unique = true, length = 30)
    private String username;

    @NotBlank(message = "Email jest wymagany")
    @Email(message = "Podaj poprawny adres email")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", message = "Email musi zawierać domenę z kropką, np. user@example.com")
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false)
    private String password;

    @NotBlank(message = "Imię jest wymagane")
    @Size(min = 2, max = 40, message = "Imię musi mieć od 2 do 40 znaków")
    @Pattern(regexp = "^[A-ZĄĆĘŁŃÓŚŹŻ][a-ząćęłńóśźżA-ZĄĆĘŁŃÓŚŹŻ -]*$", message = "Imię powinno zaczynać się wielką literą i zawierać litery")
    @Column(length = 40)
    private String firstName;

    @NotBlank(message = "Nazwisko jest wymagane")
    @Size(min = 2, max = 60, message = "Nazwisko musi mieć od 2 do 60 znaków")
    @Pattern(regexp = "^[A-ZĄĆĘŁŃÓŚŹŻ][a-ząćęłńóśźżA-ZĄĆĘŁŃÓŚŹŻ -]*$", message = "Nazwisko powinno zaczynać się wielką literą i zawierać litery")
    @Column(length = 60)
    private String lastName;

    @PastOrPresent(message = "Data urodzenia nie może być z przyszłości")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate birthDate;

    @Pattern(regexp = "^[0-9]{4,10}$", message = "Numer indeksu powinien mieć od 4 do 10 cyfr")
    @Column(length = 10)
    private String studentIndex;

    @Min(value = 1, message = "Numer grupy ćwiczeniowej musi być minimum 1")
    @Max(value = 20, message = "Numer grupy ćwiczeniowej może być maksymalnie 20")
    private Integer exerciseGroup;

    @Min(value = 1, message = "Numer grupy PS musi być minimum 1")
    @Max(value = 20, message = "Numer grupy PS może być maksymalnie 20")
    private Integer psGroup;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.ROLE_USER;

    @JsonIgnore
    @OneToMany(mappedBy = "owner")
    private List<Project> projects = new ArrayList<>();

    @JsonIgnore
    @ManyToMany(mappedBy = "members")
    private List<Project> joinedProjects = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getStudentIndex() {
        return studentIndex;
    }

    public void setStudentIndex(String studentIndex) {
        this.studentIndex = studentIndex;
    }

    public Integer getExerciseGroup() {
        return exerciseGroup;
    }

    public void setExerciseGroup(Integer exerciseGroup) {
        this.exerciseGroup = exerciseGroup;
    }

    public Integer getPsGroup() {
        return psGroup;
    }

    public void setPsGroup(Integer psGroup) {
        this.psGroup = psGroup;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public List<Project> getProjects() {
        return projects;
    }

    public void setProjects(List<Project> projects) {
        this.projects = projects;
    }

    public List<Project> getJoinedProjects() {
        return joinedProjects;
    }

    public void setJoinedProjects(List<Project> joinedProjects) {
        this.joinedProjects = joinedProjects;
    }
}
