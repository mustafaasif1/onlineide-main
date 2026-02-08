package edu.tum.ase.project.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.io.Serializable;
import java.util.Objects;

@Entity
@IdClass(SourceFileId.class)
@Table(name = "project_source_files")
@OnDelete(action = OnDeleteAction.CASCADE)
public class SourceFile implements Serializable {
    @Column(nullable = false)
    private String code;
    @Id
    @Column(nullable = false)
    private String fileName;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_project_id")
    @JsonIgnoreProperties("sourceFiles")
    private Project project;

    protected SourceFile() {
        // no-args constructor required by JPA spec
        // this one is protected since it shouldn't be used directly
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileName() {
        return fileName;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public Project getProject() {
        return project;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SourceFile that = (SourceFile) o;
        return Objects.equals(fileName, that.fileName) && Objects.equals(project, that.project);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fileName, project);
    }
}
