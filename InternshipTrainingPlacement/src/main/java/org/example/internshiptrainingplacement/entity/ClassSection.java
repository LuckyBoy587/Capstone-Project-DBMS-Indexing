package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import java.util.Objects;

@Entity
@Table(
  name = "class_section",
  uniqueConstraints = @UniqueConstraint(
    columnNames = {"department", "section", "year"}
  )
)
@Getter
@Setter
public class ClassSection {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private String id;

  @Column(nullable = false)
  private String department;   // e.g. "IT"

  @Column(nullable = false)
  private String section;      // e.g. "A"

  @Column(nullable = false)
  private int year;            // e.g. 3

  public ClassSection() {
  }

  public ClassSection(String department, String section, int year) {
    this.department = department;
    this.section = section;
    this.year = year;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    ClassSection that = (ClassSection) o;
    return year == that.year &&
           Objects.equals(department, that.department) &&
           Objects.equals(section, that.section);
  }

  @Override
  public int hashCode() {
    return Objects.hash(department, section, year);
  }
}
