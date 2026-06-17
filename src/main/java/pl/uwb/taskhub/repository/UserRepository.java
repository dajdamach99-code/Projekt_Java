package pl.uwb.taskhub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.uwb.taskhub.model.AppUser;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    List<AppUser> findAllByOrderByUsernameAsc();
}
