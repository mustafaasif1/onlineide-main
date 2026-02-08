
package edu.tum.ase.project.controller;

import edu.tum.ase.project.model.Project;
import edu.tum.ase.project.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.stream.Collectors;

@RestController
public class ProjectController {
    static final String ENDPOINT = "/api/projects";

    @Autowired
    private ProjectService projectService;

    @RequestMapping(path = ENDPOINT, method = RequestMethod.POST)
    public Project createProject(@RequestParam final String projectName, @RequestHeader("current-user") final String currentUser) {
        return this.projectService.createProject(new Project(projectName, currentUser));
    }

    @RequestMapping(path = ENDPOINT, method = RequestMethod.PUT)
    public Project updateProjectName(
            @RequestParam("projectName") String projectName,
            @RequestParam("newProjectName") String newProjectName,
            @RequestHeader(name = "current-user") String currentUser
    ) {
        final Project project = this.projectService.findByName(projectName);
        if (!project.getUsers().contains(currentUser)) {
            throw new HttpClientErrorException(HttpStatus.UNAUTHORIZED);
        }

        project.setName(newProjectName);
        return projectService.updateProject(project);
    }

    @RequestMapping(path = ENDPOINT, method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public List<Project> getProjects(@RequestHeader(name = "current-user") final String currentUser) {
        return this.projectService.getProjects().stream().filter(p -> p.getUsers().contains(currentUser)).collect(Collectors.toList());
    }

    @RequestMapping(path = ENDPOINT, method = RequestMethod.DELETE)
    public void deleteProject(@RequestParam final String projectName, @RequestHeader(name = "current-user") final String currentUser) {
        final Project project = this.projectService.findByName(projectName);
        if(!project.getUsers().contains(currentUser)) {
            throw new HttpClientErrorException(HttpStatus.UNAUTHORIZED);
        }

        this.projectService.deleteByName(projectName);
    }

    @RequestMapping(value = "/api/gitlab", produces = jakarta.ws.rs.core.MediaType.APPLICATION_JSON)
    public Object gitlab() {
        return new RestTemplate().getForEntity("https://gitlab.lrz.de/api/v4/projects", String.class);
    }
}
