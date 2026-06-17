package pl.uwb.taskhub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.uwb.taskhub.model.ColloquiumNote;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ColloquiumNoteRepository extends JpaRepository<ColloquiumNote, Long> {
    List<ColloquiumNote> findByOwnerUsernameOrderByNoteDateAsc(String username);
    List<ColloquiumNote> findByOwnerUsernameAndNoteDateOrderByTitleAsc(String username, LocalDate noteDate);
    Optional<ColloquiumNote> findByIdAndOwnerUsername(Long id, String username);
}
