package pl.uwb.taskhub.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "colloquium_notes")
public class ColloquiumNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tytuł notatki jest wymagany")
    @Size(min = 3, max = 80, message = "Tytuł musi mieć od 3 do 80 znaków")
    @Column(nullable = false, length = 80)
    private String title;

    @NotBlank(message = "Przedmiot jest wymagany")
    @Size(min = 3, max = 80, message = "Nazwa przedmiotu musi mieć od 3 do 80 znaków")
    @Column(nullable = false, length = 80)
    private String subject;

    @NotBlank(message = "Treść notatki jest wymagana")
    @Size(min = 10, max = 1500, message = "Treść notatki musi mieć od 10 do 1500 znaków")
    @Column(nullable = false, length = 1500)
    private String content;

    @NotNull(message = "Data notatki/kolokwium jest wymagana")
    @FutureOrPresent(message = "Data notatki/kolokwium nie może być z przeszłości")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate noteDate = LocalDate.now();

    @JsonIgnore
    @ManyToOne
    private AppUser owner;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDate getNoteDate() {
        return noteDate;
    }

    public void setNoteDate(LocalDate noteDate) {
        this.noteDate = noteDate;
    }

    public AppUser getOwner() {
        return owner;
    }

    public void setOwner(AppUser owner) {
        this.owner = owner;
    }
}
