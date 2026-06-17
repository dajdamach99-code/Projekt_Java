package pl.uwb.taskhub.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.uwb.taskhub.model.AppUser;
import pl.uwb.taskhub.model.ColloquiumNote;
import pl.uwb.taskhub.model.Role;
import pl.uwb.taskhub.repository.ColloquiumNoteRepository;
import pl.uwb.taskhub.repository.UserRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class ColloquiumNoteService {

    private final ColloquiumNoteRepository noteRepository;
    private final UserRepository userRepository;

    public ColloquiumNoteService(ColloquiumNoteRepository noteRepository, UserRepository userRepository) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<ColloquiumNote> findForUser(String username) {
        AppUser user = getUser(username);
        if (user.getRole() == Role.ROLE_ADMIN) {
            return noteRepository.findAll();
        }
        return noteRepository.findByOwnerUsernameOrderByNoteDateAsc(username);
    }

    @Transactional(readOnly = true)
    public List<ColloquiumNote> findTodayForUser(String username) {
        return noteRepository.findByOwnerUsernameAndNoteDateOrderByTitleAsc(username, LocalDate.now());
    }

    @Transactional(readOnly = true)
    public ColloquiumNote findById(Long id, String username) {
        AppUser user = getUser(username);
        if (user.getRole() == Role.ROLE_ADMIN) {
            return noteRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Nie znaleziono notatki"));
        }
        return noteRepository.findByIdAndOwnerUsername(id, username).orElseThrow(() -> new EntityNotFoundException("Nie znaleziono notatki lub nie masz dostępu"));
    }

    @Transactional
    public ColloquiumNote save(ColloquiumNote formNote, String username) {
        AppUser owner = getUser(username);
        if (formNote.getId() == null) {
            formNote.setOwner(owner);
            return noteRepository.save(formNote);
        }
        ColloquiumNote existing = findById(formNote.getId(), username);
        existing.setTitle(formNote.getTitle());
        existing.setSubject(formNote.getSubject());
        existing.setContent(formNote.getContent());
        existing.setNoteDate(formNote.getNoteDate());
        return noteRepository.save(existing);
    }

    @Transactional
    public void delete(Long id, String username) {
        noteRepository.delete(findById(id, username));
    }

    private AppUser getUser(String username) {
        return userRepository.findByUsername(username).orElseThrow(() -> new EntityNotFoundException("Nie znaleziono użytkownika: " + username));
    }
}
