package org.example.internshiptrainingplacement.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.example.internshiptrainingplacement.dto.AcademicCgpaResponse;
import org.example.internshiptrainingplacement.entity.AcademicMarkEntry;
import org.example.internshiptrainingplacement.entity.AcademicSemesterRecord;
import org.example.internshiptrainingplacement.entity.AcademicSubjectRecord;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.repository.AcademicMarkEntryRepository;
import org.example.internshiptrainingplacement.repository.AcademicSemesterRecordRepository;
import org.example.internshiptrainingplacement.repository.AcademicSubjectRecordRepository;
import org.example.internshiptrainingplacement.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AcademicCgpaServiceTest {

    @Mock
    private AcademicSemesterRecordRepository semesterRecordRepository;

    @Mock
    private AcademicSubjectRecordRepository subjectRecordRepository;

    @Mock
    private AcademicMarkEntryRepository markEntryRepository;

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private AcademicCgpaService service;

    @Test
    void calculateForStudent_whenNoPublishedSemesters_returnsZeroCgpa() {
        when(semesterRecordRepository.findByStudentStudentIdAndStatusInOrderByAcademicYearDescSemesterNoDesc(
                any(), any())).thenReturn(List.of());

        AcademicCgpaResponse response = service.calculateForStudent(10L);

        assertThat(response.cgpa()).isEqualByComparingTo("0.00");
        assertThat(response.academicScore()).isEqualByComparingTo("0.00");
        assertThat(response.totalSubjectsConsidered()).isEqualTo(0);
    }

    @Test
    void calculateForStudent_excludesFailedAbsentAndIncompleteSubjects() {
        AcademicSemesterRecord semester = new AcademicSemesterRecord();
        semester.setSemesterRecordId(1L);

        AcademicSubjectRecord passed = subject(11L, 4);
        AcademicSubjectRecord failed = subject(12L, 3);
        AcademicSubjectRecord absent = subject(13L, 2);
        AcademicSubjectRecord incomplete = subject(14L, 1);

        AcademicMarkEntry passedEntry = entry(passed, "80", false);
        AcademicMarkEntry failedEntry = entry(failed, "40", false);
        AcademicMarkEntry absentEntry = entry(absent, "60", true);

        when(semesterRecordRepository.findByStudentStudentIdAndStatusInOrderByAcademicYearDescSemesterNoDesc(
                any(), any())).thenReturn(List.of(semester));
        when(subjectRecordRepository.findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(1L))
                .thenReturn(List.of(passed, failed, absent, incomplete));
        when(markEntryRepository.findBySubjectRecordSemesterRecordSemesterRecordId(1L))
                .thenReturn(List.of(passedEntry, failedEntry, absentEntry));

        AcademicCgpaResponse response = service.calculateForStudent(10L);

        assertThat(response.cgpa()).isEqualByComparingTo("9.00");
        assertThat(response.academicScore()).isEqualByComparingTo("18.00");
        assertThat(response.totalSubjectsConsidered()).isEqualTo(4);
        assertThat(response.totalSubjectsPassed()).isEqualTo(1);
        assertThat(response.totalSubjectsFailed()).isEqualTo(1);
        assertThat(response.totalSubjectsAbsent()).isEqualTo(1);
        assertThat(response.totalSubjectsIncomplete()).isEqualTo(1);
        assertThat(response.totalCreditsCounted()).isEqualTo(4);
    }

    @Test
    void refreshStudentCgpaSnapshot_updatesStudentCgpaFromComputedValue() {
        AcademicSemesterRecord semester = new AcademicSemesterRecord();
        semester.setSemesterRecordId(1L);
        AcademicSubjectRecord passed = subject(21L, 3);
        AcademicMarkEntry passedEntry = entry(passed, "90", false);

        Student student = new Student();
        student.setStudentId(10L);

        when(semesterRecordRepository.findByStudentStudentIdAndStatusInOrderByAcademicYearDescSemesterNoDesc(
                any(), any())).thenReturn(List.of(semester));
        when(subjectRecordRepository.findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(1L))
                .thenReturn(List.of(passed));
        when(markEntryRepository.findBySubjectRecordSemesterRecordSemesterRecordId(1L))
                .thenReturn(List.of(passedEntry));
        when(studentRepository.findById(10L)).thenReturn(Optional.of(student));
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BigDecimal cgpa = service.refreshStudentCgpaSnapshot(10L);

        assertThat(cgpa).isEqualByComparingTo("10.00");
        assertThat(student.getCgpa()).isEqualByComparingTo("10.00");
        verify(studentRepository).save(student);
    }

    private AcademicSubjectRecord subject(Long id, int credits) {
        AcademicSubjectRecord subject = new AcademicSubjectRecord();
        subject.setSubjectRecordId(id);
        subject.setCredits(credits);
        return subject;
    }

    private AcademicMarkEntry entry(AcademicSubjectRecord subject, String total, boolean absent) {
        AcademicMarkEntry markEntry = new AcademicMarkEntry();
        markEntry.setSubjectRecord(subject);
        markEntry.setSubjectTotal(new BigDecimal(total));
        markEntry.setAbsentCia1(false);
        markEntry.setAbsentCia2(false);
        markEntry.setAbsentPractical(false);
        markEntry.setAbsentFinal(absent);
        return markEntry;
    }
}