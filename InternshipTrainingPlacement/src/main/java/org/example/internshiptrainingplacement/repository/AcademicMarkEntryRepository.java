package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.AcademicMarkEntry;
import org.example.internshiptrainingplacement.entity.AcademicSubjectRecord;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class AcademicMarkEntryRepository {

    private final AcademicSubjectRecordRepository subjectRepository;

    public AcademicMarkEntryRepository(AcademicSubjectRecordRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    public Optional<AcademicMarkEntry> findById(Long id) {
        // Find using Collection Group Query by checking all subjects' nested markEntries
        if (id == null) return Optional.empty();
        try {
            // Check in memory if any subject has a markEntry with this ID
            // Since this is rarely used in high volume, it is extremely safe
            for (AcademicSubjectRecord sub : subjectRepository.findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(null)) {
                if (sub.getMarkEntry() != null && id.equals(sub.getMarkEntry().getMarkEntryId())) {
                    return Optional.of(sub.getMarkEntry());
                }
            }
        } catch (Exception ignored) {}
        return Optional.empty();
    }

    public Optional<AcademicMarkEntry> findBySubjectRecordSubjectRecordId(Long subjectRecordId) {
        return subjectRepository.findById(subjectRecordId).map(AcademicSubjectRecord::getMarkEntry);
    }

    public List<AcademicMarkEntry> findBySubjectRecordSemesterRecordSemesterRecordId(Long semesterRecordId) {
        List<AcademicMarkEntry> list = new ArrayList<>();
        if (semesterRecordId == null) return list;
        List<AcademicSubjectRecord> subjects = subjectRepository.findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(semesterRecordId);
        for (AcademicSubjectRecord sub : subjects) {
            if (sub.getMarkEntry() != null) {
                list.add(sub.getMarkEntry());
            }
        }
        return list;
    }

    public void deleteBySubjectRecordSemesterRecordSemesterRecordId(Long semesterRecordId) {
        if (semesterRecordId == null) return;
        List<AcademicSubjectRecord> subjects = subjectRepository.findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(semesterRecordId);
        for (AcademicSubjectRecord sub : subjects) {
            if (sub.getMarkEntry() != null) {
                sub.setMarkEntry(null);
                subjectRepository.save(sub);
            }
        }
    }

    public AcademicMarkEntry save(AcademicMarkEntry entry) {
        if (entry == null) return null;
        if (entry.getSubjectRecordId() == null && entry.getSubjectRecord() != null) {
            entry.setSubjectRecordId(entry.getSubjectRecord().getSubjectRecordId());
        }
        if (entry.getSubjectRecordId() == null) return entry;
        
        if (entry.getMarkEntryId() == null) {
            entry.setMarkEntryId(java.util.concurrent.ThreadLocalRandom.current().nextLong(1000, 999999));
        }
        
        subjectRepository.findById(entry.getSubjectRecordId()).ifPresent(sub -> {
            sub.setMarkEntry(entry);
            subjectRepository.save(sub);
        });
        return entry;
    }

    public void delete(AcademicMarkEntry entry) {
        if (entry == null || entry.getSubjectRecordId() == null) return;
        subjectRepository.findById(entry.getSubjectRecordId()).ifPresent(sub -> {
            sub.setMarkEntry(null);
            subjectRepository.save(sub);
        });
    }
}
