package org.example.internshiptrainingplacement.service;

import org.example.internshiptrainingplacement.entity.ClassSection;
import org.example.internshiptrainingplacement.repository.ClassSectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ClassSectionService {

  private final ClassSectionRepository classSectionRepository;

  public ClassSectionService(ClassSectionRepository classSectionRepository) {
    this.classSectionRepository = classSectionRepository;
  }

  public ClassSection getOrCreate(String department, String section, int year) {
    String normDept = department.trim().toUpperCase();
    String normSec = section.trim().toUpperCase();
    return classSectionRepository
      .findByDepartmentAndSectionAndYear(normDept, normSec, year)
      .orElseGet(() -> {
        ClassSection cs = new ClassSection(normDept, normSec, year);
        cs.setId(String.format("%s-%s-%d", normDept, normSec, year));
        return classSectionRepository.save(cs);
      });
  }
}
