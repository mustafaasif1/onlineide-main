package edu.tum.ase.project.service;

import edu.tum.ase.project.model.Project;
import edu.tum.ase.project.model.SourceFile;
import edu.tum.ase.project.model.SourceFileId;
import edu.tum.ase.project.repository.SourceFileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SourceFileService {
    @Autowired
    private ProjectService projectService;

    @Autowired
    private SourceFileRepository sourceFileRepository;

    public SourceFile createSourceFile(final SourceFile sourceFile) {
        return this.sourceFileRepository.save(sourceFile);
    }

    public Optional<SourceFile> getSourceFile(final SourceFile sourceFile) {
        return getSourceFile(new SourceFileId(sourceFile.getFileName(), sourceFile.getProject()));
    }

    public Optional<SourceFile> getSourceFile(final String projectName, final String fileName) {
        final Project project = this.projectService.findByName(projectName);

        return getSourceFile(new SourceFileId(fileName, project));
    }

    private Optional<SourceFile> getSourceFile(final SourceFileId sourceFileId) {
        return this.sourceFileRepository.findById(sourceFileId);
    }

    public SourceFile createSourceFile(final String projectName, final SourceFile sourceFile) {
        if(sourceFile.getProject() == null) {
            sourceFile.setProject(this.projectService.findByName(projectName));
        }

        return this.sourceFileRepository.save(sourceFile);
    }

//    public SourceFile updateSourceFile(final SourceFile sourceFile)  {
//        return getSourceFile(sourceFile).map(sf -> {
//            sf.setCode(sourceFile.getCode());
//            return sf;
//        }).map(this.sourceFileRepository::save).orElse(null);

//        Optional<SourceFile> optionalSourceFile = getSourceFile(sourceFile);
//        if (optionalSourceFile.isPresent()) {
//            SourceFile existingSourceFile = optionalSourceFile.get();
//            existingSourceFile.setCode(sourceFile.getCode());
//            return sourceFileRepository.save(existingSourceFile);
//        } else {
//            return null; // or throw an exception, depending on your use case
//        }
//    }

    public SourceFile updateSourceFile(final String projectName, final SourceFile sourceFile) {
        Optional<SourceFile> existingSourceFileOpt = getSourceFile(projectName, sourceFile.getFileName());

        if(existingSourceFileOpt.isPresent()) {
            SourceFile existingSourceFile = existingSourceFileOpt.get();
            existingSourceFile.setCode(sourceFile.getCode());
            return this.sourceFileRepository.save(existingSourceFile);
        } else {
            return null;
        }
    }

    public void deleteSourceFile(final SourceFile sourceFile) {
        this.sourceFileRepository.delete(sourceFile);
    }
}
