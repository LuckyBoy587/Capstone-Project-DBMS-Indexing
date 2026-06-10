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
    return classSectionRepository
      .findByDepartmentAndSectionAndYear(department, section, year)
      .orElseGet(() -> classSectionRepository.save(
        new ClassSection(department, section, year)
      ));
  }
}
