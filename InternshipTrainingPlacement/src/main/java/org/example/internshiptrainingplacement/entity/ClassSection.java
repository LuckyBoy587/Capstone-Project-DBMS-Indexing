package org.example.internshiptrainingplacement.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClassSection {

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
}
