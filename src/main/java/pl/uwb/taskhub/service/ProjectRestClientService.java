package pl.uwb.taskhub.service;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import pl.uwb.taskhub.model.Project;

import java.util.Arrays;
import java.util.List;

@Service
public class ProjectRestClientService {

    private final RestTemplateBuilder builder;

    public ProjectRestClientService(RestTemplateBuilder builder) {
        this.builder = builder;
    }

    public List<Project> fetchProjects(String username, String password) {
        RestTemplate restTemplate = builder.basicAuthentication(username, password).build();
        Project[] projects = restTemplate.getForObject("http://localhost:8080/api/projects", Project[].class);
        if (projects == null) {
            return List.of();
        }
        return Arrays.asList(projects);
    }
}
