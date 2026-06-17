package pl.uwb.taskhub.service;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import pl.uwb.taskhub.dto.DraftProject;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProjectDraftFlushService {

    public static final String SESSION_KEY = "draftProjects";
    private final ProjectService projectService;

    public ProjectDraftFlushService(ProjectService projectService) {
        this.projectService = projectService;
    }

    @SuppressWarnings("unchecked")
    public List<DraftProject> drafts(HttpSession session) {
        Object value = session.getAttribute(SESSION_KEY);
        if (value instanceof List<?> list) {
            return (List<DraftProject>) list;
        }
        List<DraftProject> drafts = new ArrayList<>();
        session.setAttribute(SESSION_KEY, drafts);
        return drafts;
    }

    public void add(HttpSession session, DraftProject draft) {
        drafts(session).add(draft);
    }

    public void remove(HttpSession session, int index) {
        List<DraftProject> drafts = drafts(session);
        if (index >= 0 && index < drafts.size()) {
            drafts.remove(index);
        }
    }

    public int flush(HttpSession session, String username) {
        if (session == null || username == null) {
            return 0;
        }
        List<DraftProject> drafts = drafts(session);
        int count = 0;
        for (DraftProject draft : List.copyOf(drafts)) {
            projectService.save(draft.toProject(), username);
            count++;
        }
        session.removeAttribute(SESSION_KEY);
        return count;
    }
}
