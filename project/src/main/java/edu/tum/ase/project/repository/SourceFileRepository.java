package edu.tum.ase.project.repository;

import edu.tum.ase.project.model.SourceFile;
import edu.tum.ase.project.model.SourceFileId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SourceFileRepository extends JpaRepository<SourceFile, SourceFileId> {
    List<SourceFile> findByFileName(String fileName);
}
