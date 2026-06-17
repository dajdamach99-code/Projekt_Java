package pl.uwb.taskhub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.uwb.taskhub.model.Project;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByOwnerUsernameOrderByDeadlineAsc(String username);
    Optional<Project> findByIdAndOwnerUsername(Long id, String username);
    Optional<Project> findByShareTokenAndPublicSharedTrue(String shareToken);

    @Query("select distinct p from Project p left join p.members m where p.owner.username = :username or m.username = :username order by p.deadline asc")
    List<Project> findVisibleForUser(@Param("username") String username);

    @Query("select distinct p from Project p left join p.members m where p.id = :id and (p.owner.username = :username or m.username = :username)")
    Optional<Project> findVisibleById(@Param("id") Long id, @Param("username") String username);

    @Query("select p from Project p where p.owner.username <> :username and not exists (select m from p.members m where m.username = :username) order by p.deadline asc")
    List<Project> findAvailableToJoin(@Param("username") String username);
}
