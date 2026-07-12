package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.PrePersist;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "class_sections")
public class ClassSection {

    @Id
    private String id;
    private String department;
    private String section;
    private Integer year;

    public ClassSection() {}

    public ClassSection(String id, String department, String section, Integer year) {
        this.id = id;
        this.department = department;
        this.section = section;
        this.year = year;
    }

    public ClassSection(String department, String section, Integer year) {
        this.department = department;
        this.section = section;
        this.year = year;
    }

    @PrePersist
    public void ensureId() {
        if (this.id == null) {
            this.id = java.util.UUID.randomUUID().toString();
        }
    }
}
