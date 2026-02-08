package edu.tum.ase.project.controller;

import edu.tum.ase.project.model.SourceFile;
import edu.tum.ase.project.service.SourceFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

@RestController
public class SourceFileController {
    private static final String ENDPOINT = ProjectController.ENDPOINT + "/sources";

    @Autowired
    private SourceFileService sourceFileService;

    @RequestMapping(path = ENDPOINT, method = RequestMethod.GET)
    public SourceFile getSourceFile(@RequestParam final String projectName, @RequestParam final String fileName) {
        return this.sourceFileService.getSourceFile(projectName, fileName).orElse(null);
    }

    @RequestMapping(path = ENDPOINT, method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
    public SourceFile postSourceFile(@RequestParam final String projectName, @RequestBody final SourceFile sourceFile) {
        if(this.sourceFileService.getSourceFile(projectName, sourceFile.getFileName()).isPresent()) {
            System.out.println("Updating source file: " + sourceFile.getFileName() + " with code: " + sourceFile.getCode());
            return this.sourceFileService.updateSourceFile(projectName, sourceFile);
        }

        return this.sourceFileService.createSourceFile(projectName, sourceFile);
    }

    @RequestMapping(path = ENDPOINT, method = RequestMethod.DELETE, consumes = MediaType.APPLICATION_JSON_VALUE)
//    public SourceFile deleteSourceFile(@RequestBody final SourceFile sourceFile) {
    public SourceFile deleteSourceFile(@RequestParam final String projectName, @RequestParam final String fileName) {
//        System.out.println("Deleting source file: " + sourceFile.getFileName());
        SourceFile file = this.sourceFileService.getSourceFile(projectName, fileName).orElse(null);
        if (file == null) {
            System.out.println("Source file not found: " + fileName);
        }
        this.sourceFileService.deleteSourceFile(file);
        boolean isDeleted = this.sourceFileService.getSourceFile(projectName, fileName).isEmpty();
        if (isDeleted) {
            return file;
        } else {
            return null;
        }
    }
}
