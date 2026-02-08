package edu.tum.ase.project.controller;

import edu.tum.ase.project.model.Project;
import edu.tum.ase.project.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
public class UserController {
    private static final String GITLAB_USER_ENDPOINT = "https://gitlab.lrz.de/api/v4/users";

    @Autowired
    private ProjectService projectService;

    @RequestMapping(path = "/api/projects/addUser", method = RequestMethod.POST)
    public ResponseEntity<?> addUserToProject(
            @RequestParam final String projectName,
            @RequestParam final String gitlabUser,
            @RequestHeader(name = "current-user") final String currentUser,
            @RequestHeader final String authorization
    ) {
        final Project project = this.projectService.findByName(projectName);
        final Set<String> users = new HashSet<>(project.getUsers());

        if(!users.contains(currentUser)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not authorized to edit this repository!");
        }

        if(!isRealUser(gitlabUser, authorization)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Requested user does not exist on gitlab!");
        }

        users.add(gitlabUser);
        project.setUsers(users);

        this.projectService.createProject(project);
        return ResponseEntity.ok(project);
    }

    private boolean isRealUser(final String gitlabUser, final String authorization) {
        final RestTemplate template = new RestTemplate();
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        httpHeaders.setBearerAuth(authorization.replaceFirst("Bearer ?", ""));

        HttpEntity<?> entity = new HttpEntity<>("body", httpHeaders);

        final ResponseEntity<List> response = template.exchange(GITLAB_USER_ENDPOINT + "?username=" + gitlabUser, HttpMethod.GET, entity, List.class);
        return response.hasBody() && !response.getBody().isEmpty();
    }
}
