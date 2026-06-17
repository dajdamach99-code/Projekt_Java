package pl.uwb.taskhub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.uwb.taskhub.model.TaskItem;

import java.util.List;

public interface TaskRepository extends JpaRepository<TaskItem, Long> {
    List<TaskItem> findByProjectIdOrderByDeadlineAsc(Long projectId);
}
