package pl.uwb.taskhub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.uwb.taskhub.model.TaskNote;

import java.util.List;

public interface TaskNoteRepository extends JpaRepository<TaskNote, Long> {
    List<TaskNote> findByTaskIdOrderByCreatedAtDesc(Long taskId);
}
