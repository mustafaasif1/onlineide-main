package edu.tum.ase.project.model;

import java.io.Serializable;
import java.util.Objects;

public class SourceFileId implements Serializable {
    private String fileName;
    private Project project;

    public SourceFileId() {
    }

    public SourceFileId(String fileName, Project project) {
        this.fileName = fileName;
        this.project = project;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SourceFileId that = (SourceFileId) o;
        return Objects.equals(fileName, that.fileName) && Objects.equals(project, that.project);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fileName, project);
    }
}
