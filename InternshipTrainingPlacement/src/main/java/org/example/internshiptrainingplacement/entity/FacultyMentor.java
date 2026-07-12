package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "faculty_mentors")
public class FacultyMentor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long mentorId;
    private String fullName;
    private String department = "GEN";

    @Column(name = "class_section_id", insertable = false, updatable = false)
    private String classSectionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_section_id")
    private ClassSection classSection;

    private String email;
    private String passwordHash;
    private Boolean isActive = true;
    private LocalDateTime createdAt;

    public FacultyMentor() {}

    public ClassSection getClassSection() {
        if (classSection == null && classSectionId != null) {
            classSection = new ClassSection();
            classSection.setId(classSectionId);
        }
        return classSection;
    }

    public void setClassSection(ClassSection classSection) {
        this.classSection = classSection;
        if (classSection != null) {
            this.classSectionId = classSection.getId();
        }
    }
}
