package org.example.internshiptrainingplacement.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.example.internshiptrainingplacement.dto.AcademicOverviewResponse;
import org.example.internshiptrainingplacement.dto.AcademicSemesterAggregateItemResponse;
import org.example.internshiptrainingplacement.dto.AcademicSemesterDetailResponse;
import org.example.internshiptrainingplacement.dto.AcademicSemesterSummaryResponse;
import org.example.internshiptrainingplacement.dto.AcademicSemesterUpsertRequest;
import org.example.internshiptrainingplacement.dto.AcademicStudentAggregateResponse;
import org.example.internshiptrainingplacement.dto.AcademicSubjectRecordResponse;
import org.example.internshiptrainingplacement.dto.AcademicSubjectUpdateRequest;
import org.example.internshiptrainingplacement.dto.AcademicSubjectUpsertRequest;
import org.example.internshiptrainingplacement.dto.MentorAcademicMatrixRowResponse;
import org.example.internshiptrainingplacement.dto.MentorAcademicMatrixSubjectResponse;
import org.example.internshiptrainingplacement.dto.MentorAcademicStudentListItemResponse;
import org.example.internshiptrainingplacement.dto.MentorAcademicMatrixUpdateRequest;
import org.example.internshiptrainingplacement.entity.AcademicMarkAuditLog;
import org.example.internshiptrainingplacement.entity.AcademicMarkEntry;
import org.example.internshiptrainingplacement.entity.AcademicRecordStatus;
import org.example.internshiptrainingplacement.entity.AcademicSemesterRecord;
import org.example.internshiptrainingplacement.entity.AcademicSubjectRecord;
import org.example.internshiptrainingplacement.entity.AcademicSubjectType;
import org.example.internshiptrainingplacement.entity.AssessmentScheme;
import org.example.internshiptrainingplacement.entity.FacultyMentor;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.exception.UnauthorizedException;
import org.example.internshiptrainingplacement.repository.AcademicMarkAuditLogRepository;
import org.example.internshiptrainingplacement.repository.AcademicMarkEntryRepository;
import org.example.internshiptrainingplacement.repository.AcademicSemesterRecordRepository;
import org.example.internshiptrainingplacement.repository.AcademicSubjectRecordRepository;
import org.example.internshiptrainingplacement.repository.AssessmentSchemeRepository;
import org.example.internshiptrainingplacement.repository.PlacementCellUserRepository;
import org.example.internshiptrainingplacement.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AcademicPerformanceService {

    private static final List<String> STUDENT_VISIBLE_STATUSES =
            List.of(AcademicRecordStatus.PUBLISHED.getValue(), AcademicRecordStatus.LOCKED.getValue());
    private static final String DEFAULT_REGULATION = "R2021";
    private static final String DEFAULT_SCHEME_NAME = "SKCET_DEFAULT_2026";
        private static final BigDecimal CIA_EXAM_MAX = BigDecimal.valueOf(50);
        private static final BigDecimal PRACTICAL_EXAM_MAX = BigDecimal.valueOf(100);
        private static final BigDecimal FINAL_EXAM_MAX = BigDecimal.valueOf(100);

    private static final Map<Integer, List<SemesterSubjectTemplate>> SEMESTER_SUBJECT_TEMPLATES = Map.of(
        6,
        List.of(
            new SemesterSubjectTemplate("23IT602", "CAPSTONE PROJECT", AcademicSubjectType.PRACTICAL, 4),
            new SemesterSubjectTemplate("23IT901", "ADVANCED MACHINE LEARNING TECHNIQUES", AcademicSubjectType.THEORY, 3),
            new SemesterSubjectTemplate("23IT601", "Principles of Communication Systems", AcademicSubjectType.THEORY, 3),
            new SemesterSubjectTemplate("23ITC01", "Internet of Things", AcademicSubjectType.THEORY, 3),
            new SemesterSubjectTemplate("23CSC04", "Principles of Compiler Design", AcademicSubjectType.THEORY, 3),
            new SemesterSubjectTemplate("23CSC02", "Machine Learning Techniques", AcademicSubjectType.THEORY, 3),
            new SemesterSubjectTemplate("23IT902", "Natural Language Processing", AcademicSubjectType.THEORY, 3)
        )
    );

    private record SemesterSubjectTemplate(String subjectCode,
                       String subjectName,
                       AcademicSubjectType subjectType,
                       int credits) {
    }

    private final AuthenticatedStudentService authenticatedStudentService;
    private final AuthenticatedFacultyMentorService authenticatedFacultyMentorService;
    private final DepartmentCatalogService departmentCatalogService;
    private final StudentRepository studentRepository;
    private final PlacementCellUserRepository placementCellUserRepository;
    private final AcademicSemesterRecordRepository semesterRecordRepository;
    private final AcademicSubjectRecordRepository subjectRecordRepository;
    private final AcademicMarkEntryRepository markEntryRepository;
    private final AssessmentSchemeRepository assessmentSchemeRepository;
    private final AcademicMarkAuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;
    private final AcademicCgpaService academicCgpaService;
    private final ReadinessService readinessService;

    public AcademicPerformanceService(AuthenticatedStudentService authenticatedStudentService,
                                      AuthenticatedFacultyMentorService authenticatedFacultyMentorService,
                                      DepartmentCatalogService departmentCatalogService,
                                      StudentRepository studentRepository,
                                      PlacementCellUserRepository placementCellUserRepository,
                                      AcademicSemesterRecordRepository semesterRecordRepository,
                                      AcademicSubjectRecordRepository subjectRecordRepository,
                                      AcademicMarkEntryRepository markEntryRepository,
                                      AssessmentSchemeRepository assessmentSchemeRepository,
                                      AcademicMarkAuditLogRepository auditLogRepository,
                                      ObjectMapper objectMapper,
                                      AcademicCgpaService academicCgpaService,
                                      ReadinessService readinessService) {
        this.authenticatedStudentService = authenticatedStudentService;
        this.authenticatedFacultyMentorService = authenticatedFacultyMentorService;
        this.departmentCatalogService = departmentCatalogService;
        this.studentRepository = studentRepository;
        this.placementCellUserRepository = placementCellUserRepository;
        this.semesterRecordRepository = semesterRecordRepository;
        this.subjectRecordRepository = subjectRecordRepository;
        this.markEntryRepository = markEntryRepository;
        this.assessmentSchemeRepository = assessmentSchemeRepository;
        this.auditLogRepository = auditLogRepository;
        this.objectMapper = objectMapper;
        this.academicCgpaService = academicCgpaService;
        this.readinessService = readinessService;
    }

    @Transactional(readOnly = true)
    public AcademicOverviewResponse getMyAcademicOverview() {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        List<AcademicSemesterRecord> records = semesterRecordRepository
                .findByStudentStudentIdAndStatusInOrderByAcademicYearDescSemesterNoDesc(
                        student.getStudentId(), STUDENT_VISIBLE_STATUSES);
        return toOverview(student, records, true);
    }

    @Transactional(readOnly = true)
    public AcademicSemesterDetailResponse getMySemesterDetail(Integer semesterNo, Integer academicYear) {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        AcademicSemesterRecord record;

        if (academicYear != null) {
            record = semesterRecordRepository
                    .findByStudentStudentIdAndSemesterNoAndAcademicYearAndStatusIn(
                            student.getStudentId(), semesterNo, academicYear, STUDENT_VISIBLE_STATUSES)
                    .orElseThrow(() -> new ResourceNotFoundException("Published semester record not found"));
        } else {
            record = semesterRecordRepository
                    .findTopByStudentStudentIdAndSemesterNoAndStatusInOrderByAcademicYearDescSemesterRecordIdDesc(
                            student.getStudentId(), semesterNo, STUDENT_VISIBLE_STATUSES)
                    .orElseThrow(() -> new ResourceNotFoundException("Published semester record not found"));
        }

        return toDetail(record);
    }

    @Transactional(readOnly = true)
    public AcademicOverviewResponse getMentorStudentAcademics(Long studentId) {
        FacultyMentor mentor = authenticatedFacultyMentorService.getAuthenticatedMentor();
        ensureMentorCanAccessStudent(mentor, studentId);

        Student student = getActiveStudent(studentId);
        List<AcademicSemesterRecord> records = semesterRecordRepository
                .findByStudentStudentIdOrderByAcademicYearDescSemesterNoDesc(studentId);
        return toOverview(student, records, false);
    }

    @Transactional(readOnly = true)
    public Page<MentorAcademicStudentListItemResponse> getMentorAcademicStudents(Integer academicYear,
                                                                                  Pageable pageable) {
        FacultyMentor mentor = authenticatedFacultyMentorService.getAuthenticatedMentor();

        if (mentor.getClassSection() == null && academicYear == null) {
            throw new BadRequestException("Academic year filter is required when no class section is assigned");
        }

        Page<Student> students;
        if (mentor.getClassSection() != null) {
            List<Student> studentList = studentRepository.findByClassSection(mentor.getClassSection());
            if (academicYear != null) {
                studentList = studentList.stream()
                        .filter(s -> academicYear.equals(s.getGraduationYear()))
                        .collect(Collectors.toList());
            }
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), studentList.size());
            List<Student> subList = (start <= end && start < studentList.size()) ? studentList.subList(start, end) : java.util.Collections.emptyList();
            students = new org.springframework.data.domain.PageImpl<>(subList, pageable, studentList.size());
        } else {
            String mentorDepartmentCode = requireMentorDepartment(mentor);
            students = studentRepository.findStudentsByDepartmentValuesAndAcademicYear(
                departmentCatalogService.mentorDepartmentSearchValues(mentorDepartmentCode),
                    academicYear,
                    pageable);
        }

        return students.map(student -> new MentorAcademicStudentListItemResponse(
                student.getStudentId(),
                student.getFullName(),
                student.getCollegeRollNo(),
            normalizeDepartmentCode(student.getDepartment()),
                student.getGraduationYear()
        ));
    }

    public MentorAcademicMatrixRowResponse getMentorStudentAcademicMatrix(Long studentId,
                                                                          Integer academicYear,
                                                                          Integer semesterNo) {
        FacultyMentor mentor = authenticatedFacultyMentorService.getAuthenticatedMentor();
        ensureMentorCanAccessStudent(mentor, studentId);

        if (semesterNo == null || semesterNo < 1 || semesterNo > 12) {
            throw new BadRequestException("Semester must be between 1 and 12");
        }

        Student student = getActiveStudent(studentId);
        if (academicYear == null) {
            academicYear = student.getGraduationYear() != null ? student.getGraduationYear() : 2026;
        }

        List<SemesterSubjectTemplate> templates = getSemesterTemplates(semesterNo);
        return buildMentorMatrixRow(student, semesterNo, academicYear, templates);
    }

    public Page<MentorAcademicMatrixRowResponse> getMentorAcademicMatrix(Integer academicYear,
                                                                         Integer semesterNo,
                                                                         Pageable pageable) {
        FacultyMentor mentor = authenticatedFacultyMentorService.getAuthenticatedMentor();

        if (semesterNo == null || semesterNo < 1 || semesterNo > 12) {
            throw new BadRequestException("Semester must be between 1 and 12");
        }

        if (mentor.getClassSection() == null && academicYear == null) {
            throw new BadRequestException("Academic year filter is required when no class section is assigned");
        }

        List<SemesterSubjectTemplate> templates = getSemesterTemplates(semesterNo);

        Page<Student> students;
        if (mentor.getClassSection() != null) {
            List<Student> studentList = studentRepository.findByClassSection(mentor.getClassSection());
            if (academicYear != null) {
                studentList = studentList.stream()
                        .filter(s -> academicYear.equals(s.getGraduationYear()))
                        .collect(Collectors.toList());
            }
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), studentList.size());
            List<Student> subList = (start <= end && start < studentList.size()) ? studentList.subList(start, end) : java.util.Collections.emptyList();
            students = new org.springframework.data.domain.PageImpl<>(subList, pageable, studentList.size());
        } else {
            String mentorDepartmentCode = requireMentorDepartment(mentor);
            students = studentRepository.findStudentsByDepartmentValuesAndAcademicYear(
                departmentCatalogService.mentorDepartmentSearchValues(mentorDepartmentCode),
                    academicYear,
                    pageable);
        }

        List<Student> studentList = students.getContent();
        if (studentList.isEmpty()) {
            return students.map(student -> null);
        }

        // Group students by their academic year to query semesters efficiently
        Map<Integer, List<Long>> studentIdsByYear = studentList.stream()
                .collect(Collectors.groupingBy(
                        student -> academicYear != null ? academicYear : (student.getGraduationYear() != null ? student.getGraduationYear() : 2026),
                        Collectors.mapping(Student::getStudentId, Collectors.toList())
                ));

        List<AcademicSemesterRecord> existingSemesters = new ArrayList<>();
        for (Map.Entry<Integer, List<Long>> entry : studentIdsByYear.entrySet()) {
            existingSemesters.addAll(semesterRecordRepository.findByStudent_StudentIdInAndSemesterNoAndAcademicYear(
                    entry.getValue(), semesterNo, entry.getKey()));
        }

        Map<Long, AcademicSemesterRecord> semesterMap = existingSemesters.stream()
                .collect(Collectors.toMap(r -> r.getStudent().getStudentId(), Function.identity()));

        // Create missing semester records in bulk
        List<AcademicSemesterRecord> toSaveSemesters = new ArrayList<>();
        for (Student student : studentList) {
            if (!semesterMap.containsKey(student.getStudentId())) {
                Integer yearToUse = academicYear != null ? academicYear : (student.getGraduationYear() != null ? student.getGraduationYear() : 2026);
                AcademicSemesterRecord created = new AcademicSemesterRecord();
                created.setStudent(student);
                created.setSemesterNo(semesterNo);
                created.setAcademicYear(yearToUse);
                created.setRegulation(DEFAULT_REGULATION);
                created.setSchemeName(DEFAULT_SCHEME_NAME);
                created.setStatus(AcademicRecordStatus.DRAFT.getValue());
                created.setTotalMarks(BigDecimal.ZERO);
                created.setTotalCredits(0);
                created.setAcademicScore(BigDecimal.ZERO);
                toSaveSemesters.add(created);
            }
        }
        if (!toSaveSemesters.isEmpty()) {
            List<AcademicSemesterRecord> saved = semesterRecordRepository.saveAll(toSaveSemesters);
            for (AcademicSemesterRecord r : saved) {
                semesterMap.put(r.getStudent().getStudentId(), r);
            }
        }

        // 2. Bulk load existing subject records
        List<Long> semesterIds = semesterMap.values().stream().map(AcademicSemesterRecord::getSemesterRecordId).collect(Collectors.toList());
        List<AcademicSubjectRecord> existingSubjects = subjectRecordRepository.findBySemesterRecord_SemesterRecordIdIn(semesterIds);

        Map<Long, List<AcademicSubjectRecord>> subjectsBySemester = existingSubjects.stream()
                .collect(Collectors.groupingBy(s -> s.getSemesterRecord().getSemesterRecordId()));

        // Ensure every semester record has the template subjects created
        List<AcademicSubjectRecord> toSaveSubjects = new ArrayList<>();
        for (AcademicSemesterRecord sem : semesterMap.values()) {
            List<AcademicSubjectRecord> semSubjects = subjectsBySemester.computeIfAbsent(sem.getSemesterRecordId(), k -> new ArrayList<>());
            Map<String, AcademicSubjectRecord> subjectByCode = semSubjects.stream()
                    .collect(Collectors.toMap(s -> s.getSubjectCode().toUpperCase(Locale.ROOT), Function.identity(), (a, b) -> a));

            for (SemesterSubjectTemplate template : templates) {
                String templateCode = template.subjectCode().toUpperCase(Locale.ROOT);
                if (!subjectByCode.containsKey(templateCode)) {
                    AcademicSubjectRecord created = new AcademicSubjectRecord();
                    created.setSemesterRecord(sem);
                    created.setSubjectCode(templateCode);
                    created.setSubjectName(template.subjectName());
                    created.setSubjectType(template.subjectType().name());
                    created.setCredits(template.credits());
                    created.setSchemeName(sem.getSchemeName());
                    toSaveSubjects.add(created);
                }
            }
        }
        if (!toSaveSubjects.isEmpty()) {
            List<AcademicSubjectRecord> savedSubjects = subjectRecordRepository.saveAll(toSaveSubjects);
            for (AcademicSubjectRecord s : savedSubjects) {
                subjectsBySemester.get(s.getSemesterRecord().getSemesterRecordId()).add(s);
            }
        }

        // 3. Bulk load mark entries
        List<Long> allSubjectIds = subjectsBySemester.values().stream()
                .flatMap(List::stream)
                .map(AcademicSubjectRecord::getSubjectRecordId)
                .collect(Collectors.toList());

        List<AcademicMarkEntry> existingMarks = markEntryRepository.findBySubjectRecord_SubjectRecordIdIn(allSubjectIds);
        Map<Long, AcademicMarkEntry> marksBySubjectId = existingMarks.stream()
                .collect(Collectors.toMap(m -> m.getSubjectRecord().getSubjectRecordId(), Function.identity()));

        return students.map(student -> {
            AcademicSemesterRecord semesterRecord = semesterMap.get(student.getStudentId());
            List<AcademicSubjectRecord> semSubjects = subjectsBySemester.getOrDefault(semesterRecord.getSemesterRecordId(), List.of());
            Map<String, AcademicSubjectRecord> subjectByCode = semSubjects.stream()
                    .collect(Collectors.toMap(s -> s.getSubjectCode().toUpperCase(Locale.ROOT), Function.identity(), (a, b) -> a));

            List<MentorAcademicMatrixSubjectResponse> subjectsList = new ArrayList<>();
            for (SemesterSubjectTemplate template : templates) {
                String templateCode = template.subjectCode().toUpperCase(Locale.ROOT);
                AcademicSubjectRecord subjectRecord = subjectByCode.get(templateCode);
                AcademicMarkEntry markEntry = marksBySubjectId.get(subjectRecord.getSubjectRecordId());

                subjectsList.add(new MentorAcademicMatrixSubjectResponse(
                        subjectRecord.getSubjectRecordId(),
                        subjectRecord.getSubjectCode(),
                        subjectRecord.getSubjectName(),
                        subjectRecord.getSubjectType(),
                        subjectRecord.getCredits(),
                        markEntry != null ? nullableScale(markEntry.getCia1()) : null,
                        markEntry != null ? nullableScale(markEntry.getCia2()) : null,
                        markEntry != null ? nullableScale(markEntry.getPracticalExam()) : null,
                        markEntry != null ? nullableScale(markEntry.getFinalExam()) : null,
                        markEntry != null && Boolean.TRUE.equals(markEntry.getAbsentCia1()),
                        markEntry != null && Boolean.TRUE.equals(markEntry.getAbsentCia2()),
                        markEntry != null && Boolean.TRUE.equals(markEntry.getAbsentPractical()),
                        markEntry != null && Boolean.TRUE.equals(markEntry.getAbsentFinal()),
                        markEntry != null ? markEntry.getRemarks() : null,
                        markEntry != null ? safeScale(markEntry.getSubjectTotal()) : BigDecimal.ZERO
                ));
            }

            return new MentorAcademicMatrixRowResponse(
                    student.getStudentId(),
                    student.getFullName(),
                    student.getCollegeRollNo(),
                    normalizeDepartmentCode(student.getDepartment()),
                    student.getGraduationYear(),
                    semesterRecord.getSemesterRecordId(),
                    semesterRecord.getStatus(),
                    subjectsList
            );
        });
    }

    public AcademicSemesterDetailResponse upsertMentorSemester(Long studentId,
                                                               Integer semesterNo,
                                                               AcademicSemesterUpsertRequest request) {
        FacultyMentor mentor = authenticatedFacultyMentorService.getAuthenticatedMentor();
        ensureMentorCanAccessStudent(mentor, studentId);

        Student student = getActiveStudent(studentId);
        validateSubjects(request.subjects());

        AcademicSemesterRecord semesterRecord = semesterRecordRepository
                .findByStudentStudentIdAndSemesterNoAndAcademicYear(studentId, semesterNo, request.academicYear())
                .orElseGet(AcademicSemesterRecord::new);

        if (semesterRecord.getSemesterRecordId() != null
                && AcademicRecordStatus.fromValue(semesterRecord.getStatus()) != AcademicRecordStatus.DRAFT) {
            throw new BadRequestException("Semester record cannot be edited after publish");
        }

        semesterRecord.setStudent(student);
        semesterRecord.setSemesterNo(semesterNo);
        semesterRecord.setAcademicYear(request.academicYear());
        semesterRecord.setRegulation(trimToNull(request.regulation()));
        semesterRecord.setSchemeName(request.schemeName().trim());
        semesterRecord.setStatus(AcademicRecordStatus.DRAFT.getValue());
        semesterRecord.setPublishedBy(null);
        semesterRecord.setPublishedAt(null);
        semesterRecord.setTotalMarks(BigDecimal.ZERO);
        semesterRecord.setTotalCredits(0);
        semesterRecord.setAcademicScore(BigDecimal.ZERO);

        AcademicSemesterRecord savedSemester = semesterRecordRepository.save(semesterRecord);

        markEntryRepository.deleteBySubjectRecordSemesterRecordSemesterRecordId(savedSemester.getStudentId(), savedSemester.getSemesterRecordId());
        subjectRecordRepository.deleteBySemesterRecordSemesterRecordId(savedSemester.getStudentId(), savedSemester.getSemesterRecordId());

        for (AcademicSubjectUpsertRequest subjectRequest : request.subjects()) {
            AcademicSubjectType subjectType = parseSubjectType(subjectRequest.subjectType());
            AssessmentScheme scheme = getActiveScheme(savedSemester.getSchemeName(), subjectType);

            AcademicSubjectRecord subjectRecord = new AcademicSubjectRecord();
            subjectRecord.setSemesterRecord(savedSemester);
            subjectRecord.setSubjectCode(subjectRequest.subjectCode().trim().toUpperCase(Locale.ROOT));
            subjectRecord.setSubjectName(subjectRequest.subjectName().trim());
            subjectRecord.setSubjectType(subjectType.name());
            subjectRecord.setCredits(subjectRequest.credits());
            subjectRecord.setSchemeName(savedSemester.getSchemeName());
            AcademicSubjectRecord savedSubject = subjectRecordRepository.save(subjectRecord);

            AcademicMarkEntry markEntry = new AcademicMarkEntry();
            markEntry.setSubjectRecord(savedSubject);
            setMarkFields(markEntry,
                    subjectRequest.cia1(),
                    subjectRequest.cia2(),
                    subjectRequest.practicalExam(),
                    subjectRequest.finalExam(),
                    subjectRequest.absentCia1(),
                    subjectRequest.absentCia2(),
                    subjectRequest.absentPractical(),
                    subjectRequest.absentFinal(),
                    subjectRequest.remarks(),
                    mentor.getEmail());

            validateMarkEntry(savedSubject, markEntry, scheme, false);
            markEntry.setSubjectTotal(computeSubjectTotal(markEntry, scheme));
            markEntryRepository.save(markEntry);
        }

        recomputeSemesterMetrics(savedSemester);
        AcademicSemesterRecord recalculated = semesterRecordRepository.save(savedSemester);

        recordAudit(
                recalculated,
                null,
                "UPSERT_DRAFT",
                mentor.getEmail(),
                null,
                Map.of("semesterNo", semesterNo,
                        "academicYear", request.academicYear(),
                        "subjects", request.subjects().size(),
                        "status", recalculated.getStatus())
        );

        return toDetail(recalculated);
    }

    public AcademicSubjectRecordResponse updateSubjectRecord(Long subjectRecordId, AcademicSubjectUpdateRequest request) {
        FacultyMentor mentor = authenticatedFacultyMentorService.getAuthenticatedMentor();

        AcademicSubjectRecord subjectRecord = subjectRecordRepository.findById(subjectRecordId)
                .orElseThrow(() -> new ResourceNotFoundException("Academic subject record not found"));

        AcademicSemesterRecord semesterRecord = subjectRecord.getSemesterRecord();
        ensureMentorCanAccessStudent(mentor, semesterRecord.getStudent().getStudentId());

        if (AcademicRecordStatus.fromValue(semesterRecord.getStatus()) != AcademicRecordStatus.DRAFT) {
            throw new BadRequestException("Semester record cannot be edited after publish");
        }

        AcademicSubjectType subjectType = parseSubjectType(request.subjectType());
        String schemeName = trimToNull(request.schemeName()) != null
                ? request.schemeName().trim()
                : semesterRecord.getSchemeName();
        AssessmentScheme scheme = getActiveScheme(schemeName, subjectType);

        subjectRecord.setSubjectCode(request.subjectCode().trim().toUpperCase(Locale.ROOT));
        subjectRecord.setSubjectName(request.subjectName().trim());
        subjectRecord.setSubjectType(subjectType.name());
        subjectRecord.setCredits(request.credits());
        subjectRecord.setSchemeName(schemeName);
        AcademicSubjectRecord savedSubject = subjectRecordRepository.save(subjectRecord);

        AcademicMarkEntry markEntry = markEntryRepository.findBySubjectRecordSubjectRecordId(subjectRecordId)
                .orElseGet(AcademicMarkEntry::new);
        markEntry.setSubjectRecord(savedSubject);
        setMarkFields(markEntry,
                request.cia1(),
                request.cia2(),
                request.practicalExam(),
                request.finalExam(),
                request.absentCia1(),
                request.absentCia2(),
                request.absentPractical(),
                request.absentFinal(),
                request.remarks(),
                mentor.getEmail());

        validateMarkEntry(savedSubject, markEntry, scheme, false);
        markEntry.setSubjectTotal(computeSubjectTotal(markEntry, scheme));
        AcademicMarkEntry savedMark = markEntryRepository.save(markEntry);

        recomputeSemesterMetrics(semesterRecord);
        semesterRecordRepository.save(semesterRecord);

        recordAudit(
                semesterRecord,
                savedSubject,
                "UPDATE_SUBJECT",
                mentor.getEmail(),
                null,
                Map.of("subjectRecordId", savedSubject.getSubjectRecordId(),
                        "subjectCode", savedSubject.getSubjectCode(),
                        "subjectTotal", savedMark.getSubjectTotal())
        );

        return toSubjectResponse(savedSubject, savedMark, scheme);
    }

    public MentorAcademicMatrixRowResponse upsertMentorMatrixRow(Long studentId,
                                                                  MentorAcademicMatrixUpdateRequest request) {
        FacultyMentor mentor = authenticatedFacultyMentorService.getAuthenticatedMentor();
        ensureMentorCanAccessStudent(mentor, studentId);

        if (request.semesterNo() == null || request.semesterNo() < 1 || request.semesterNo() > 12) {
            throw new BadRequestException("Semester must be between 1 and 12");
        }
        if (request.academicYear() == null) {
            throw new BadRequestException("Academic year is required");
        }

        Student student = getActiveStudent(studentId);
        List<SemesterSubjectTemplate> templates = getSemesterTemplates(request.semesterNo());
        SemesterSubjectTemplate template = getTemplateForSubject(templates, request.subjectCode());

        AcademicSemesterRecord semesterRecord = getOrCreateSemesterRecord(
                student,
                request.semesterNo(),
                request.academicYear());

        if (AcademicRecordStatus.fromValue(semesterRecord.getStatus()) != AcademicRecordStatus.DRAFT) {
            throw new BadRequestException("Semester record cannot be edited after publish");
        }

        AcademicSubjectRecord subjectRecord = getOrCreateSubjectRecord(semesterRecord, template);
        AssessmentScheme scheme = getActiveScheme(subjectRecord.getSchemeName(), template.subjectType());

        AcademicMarkEntry markEntry = markEntryRepository.findBySubjectRecordSubjectRecordId(subjectRecord.getSubjectRecordId())
                .orElseGet(AcademicMarkEntry::new);
        markEntry.setSubjectRecord(subjectRecord);
        setMarkFields(markEntry,
                request.cia1(),
                request.cia2(),
                request.practicalExam(),
                request.finalExam(),
                request.absentCia1(),
                request.absentCia2(),
                request.absentPractical(),
                request.absentFinal(),
                request.remarks(),
                mentor.getEmail());

        validateMarkEntry(subjectRecord, markEntry, scheme, false);
        markEntry.setSubjectTotal(computeSubjectTotal(markEntry, scheme));
        AcademicMarkEntry savedMark = markEntryRepository.save(markEntry);

        recomputeSemesterMetrics(semesterRecord);
        AcademicSemesterRecord recalculatedSemester = semesterRecordRepository.save(semesterRecord);

        recordAudit(
                recalculatedSemester,
                subjectRecord,
                "MATRIX_UPDATE",
                mentor.getEmail(),
                null,
                Map.of("studentId", studentId,
                        "semesterNo", recalculatedSemester.getSemesterNo(),
                        "academicYear", recalculatedSemester.getAcademicYear(),
                        "subjectCode", subjectRecord.getSubjectCode(),
                        "subjectTotal", safeScale(savedMark.getSubjectTotal()))
        );

        return buildMentorMatrixRow(student, request.semesterNo(), request.academicYear(), templates);
    }

    public AcademicSemesterSummaryResponse publishSemester(Long semesterRecordId) {
        return publishSemester(semesterRecordId, null);
    }

    public AcademicSemesterSummaryResponse publishSemester(Long semesterRecordId, AcademicSemesterRecord preloadedRecord) {
        FacultyMentor mentor = authenticatedFacultyMentorService.getAuthenticatedMentor();
        AcademicSemesterRecord semesterRecord = preloadedRecord;
        if (semesterRecord == null) {
            semesterRecord = semesterRecordRepository.findById(semesterRecordId)
                    .orElseThrow(() -> new ResourceNotFoundException("Academic semester record not found"));
        }

        ensureMentorCanAccessStudent(mentor, semesterRecord.getStudent().getStudentId());
        assertStatus(semesterRecord, AcademicRecordStatus.DRAFT, "Only draft records can be published");

        List<AcademicSubjectRecord> subjects = alignSemesterSubjectsToConfiguredTemplate(semesterRecord);
        if (subjects.isEmpty()) {
            throw new BadRequestException("Cannot publish semester without subjects");
        }

        Map<Long, AcademicMarkEntry> markEntries = markEntryRepository
                .findBySubjectRecordSemesterRecordSemesterRecordId(semesterRecord.getStudentId(), semesterRecord.getSemesterRecordId())
                .stream()
                .collect(Collectors.toMap(m -> m.getSubjectRecord().getSubjectRecordId(), Function.identity()));

        for (AcademicSubjectRecord subject : subjects) {
            AcademicMarkEntry markEntry = markEntries.get(subject.getSubjectRecordId());
            if (markEntry == null) {
                markEntry = new AcademicMarkEntry();
                markEntry.setSubjectRecord(subject);
                setMarkFields(markEntry, null, null, null, null, false, false, false, false, "Auto-initialized", mentor.getEmail());
                markEntry.setSubjectTotal(BigDecimal.ZERO);
                markEntryRepository.save(markEntry);
                markEntries.put(subject.getSubjectRecordId(), markEntry);
            }
            AssessmentScheme scheme = getActiveScheme(subject.getSchemeName(), parseSubjectType(subject.getSubjectType()));
            validateMarkEntry(subject, markEntry, scheme, true);
            markEntry.setSubjectTotal(computeSubjectTotal(markEntry, scheme));
            markEntryRepository.save(markEntry);
        }

        recomputeSemesterMetrics(semesterRecord);

        semesterRecord.setStatus(AcademicRecordStatus.PUBLISHED.getValue());
        semesterRecord.setPublishedBy(mentor.getEmail());
        semesterRecord.setPublishedAt(LocalDateTime.now());

        AcademicSemesterRecord saved = semesterRecordRepository.save(semesterRecord);

        recordAudit(saved,
                null,
                "PUBLISH",
                mentor.getEmail(),
                Map.of("status", AcademicRecordStatus.DRAFT.getValue()),
                Map.of("status", saved.getStatus(), "publishedAt", saved.getPublishedAt()));

        academicCgpaService.refreshStudentCgpaSnapshot(saved.getStudent().getStudentId());
        readinessService.recalculateForStudent(saved.getStudent());

        return toSummary(saved);
    }

    @org.springframework.transaction.annotation.Transactional
    public void publishAllSemestersForMentor(Integer academicYear, Integer semesterNo) {
        FacultyMentor mentor = authenticatedFacultyMentorService.getAuthenticatedMentor();
        
        if (semesterNo == null || semesterNo < 1 || semesterNo > 12) {
            throw new BadRequestException("Semester must be between 1 and 12");
        }

        List<Student> students;
        if (mentor.getClassSection() != null) {
            students = studentRepository.findByClassSection(mentor.getClassSection());
            if (academicYear != null) {
                students = students.stream()
                        .filter(s -> academicYear.equals(s.getGraduationYear()))
                        .collect(Collectors.toList());
            }
        } else {
            String mentorDepartmentCode = requireMentorDepartment(mentor);
            students = studentRepository.findStudentsByDepartmentValuesAndAcademicYear(
                departmentCatalogService.mentorDepartmentSearchValues(mentorDepartmentCode),
                    academicYear,
                    org.springframework.data.domain.Pageable.unpaged()).getContent();
        }

        if (students.isEmpty()) {
            throw new BadRequestException("No students assigned to this mentor");
        }

        List<AcademicSemesterRecord> recordsToPublish = new ArrayList<>();
        for (Student student : students) {
            java.util.Optional<AcademicSemesterRecord> recordOpt = semesterRecordRepository
                    .findByStudentStudentIdAndSemesterNoAndAcademicYear(student.getStudentId(), semesterNo, academicYear);
            
            if (recordOpt.isEmpty()) {
                throw new BadRequestException("Cannot publish: Student " + student.getFullName() + " does not have academic records saved yet.");
            }
            
            AcademicSemesterRecord record = recordOpt.get();
            if (AcademicRecordStatus.fromValue(record.getStatus()) == AcademicRecordStatus.DRAFT) {
                recordsToPublish.add(record);
            }
        }

        if (recordsToPublish.isEmpty()) {
            throw new BadRequestException("All academic records are already published or no draft records found.");
        }

        for (AcademicSemesterRecord record : recordsToPublish) {
            publishSemester(record.getSemesterRecordId(), record);
        }
    }

    private List<AcademicSubjectRecord> alignSemesterSubjectsToConfiguredTemplate(AcademicSemesterRecord semesterRecord) {
        List<AcademicSubjectRecord> existingSubjects = subjectRecordRepository
                .findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(semesterRecord.getStudentId(), semesterRecord.getSemesterRecordId());

        List<SemesterSubjectTemplate> templates = SEMESTER_SUBJECT_TEMPLATES.get(semesterRecord.getSemesterNo());
        if (templates == null || templates.isEmpty()) {
            return existingSubjects;
        }

        Set<String> allowedSubjectCodes = templates.stream()
                .map(template -> template.subjectCode().toUpperCase(Locale.ROOT))
                .collect(Collectors.toSet());

        List<AcademicSubjectRecord> staleSubjects = existingSubjects.stream()
                .filter(subject -> !allowedSubjectCodes.contains(subject.getSubjectCode().toUpperCase(Locale.ROOT)))
                .toList();

        if (!staleSubjects.isEmpty()) {
            subjectRecordRepository.deleteAll(staleSubjects);
        }

        // Refetch and build lookup map
        existingSubjects = subjectRecordRepository
                .findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(semesterRecord.getStudentId(), semesterRecord.getSemesterRecordId());

        Map<String, AcademicSubjectRecord> subjectByCode = existingSubjects.stream()
                .collect(Collectors.toMap(
                        subject -> subject.getSubjectCode().toUpperCase(Locale.ROOT),
                        Function.identity(),
                        (left, right) -> left));

        boolean updated = false;
        for (SemesterSubjectTemplate template : templates) {
            String templateCode = template.subjectCode().toUpperCase(Locale.ROOT);
            if (!subjectByCode.containsKey(templateCode)) {
                getOrCreateSubjectRecord(semesterRecord, template);
                updated = true;
            }
        }

        if (updated) {
            existingSubjects = subjectRecordRepository
                    .findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(semesterRecord.getStudentId(), semesterRecord.getSemesterRecordId());
        }

        return existingSubjects;
    }

    public AcademicSemesterSummaryResponse lockSemester(Long semesterRecordId) {
        FacultyMentor mentor = authenticatedFacultyMentorService.getAuthenticatedMentor();
        AcademicSemesterRecord semesterRecord = semesterRecordRepository.findById(semesterRecordId)
                .orElseThrow(() -> new ResourceNotFoundException("Academic semester record not found"));

        ensureMentorCanAccessStudent(mentor, semesterRecord.getStudent().getStudentId());
        assertStatus(semesterRecord, AcademicRecordStatus.PUBLISHED, "Only published records can be locked");

        semesterRecord.setStatus(AcademicRecordStatus.LOCKED.getValue());
        AcademicSemesterRecord saved = semesterRecordRepository.save(semesterRecord);

        recordAudit(saved,
                null,
                "LOCK",
                mentor.getEmail(),
                Map.of("status", AcademicRecordStatus.PUBLISHED.getValue()),
                Map.of("status", saved.getStatus()));

        academicCgpaService.refreshStudentCgpaSnapshot(saved.getStudent().getStudentId());
        readinessService.recalculateForStudent(saved.getStudent());

        return toSummary(saved);
    }

    @Transactional(readOnly = true)
    public AcademicStudentAggregateResponse getPlacementCellStudentAggregate(Long studentId, String actorEmail) {
        placementCellUserRepository.findByEmailIgnoreCaseAndIsActiveTrue(actorEmail)
                .orElseThrow(() -> new UnauthorizedException("Placement cell access required"));

        Student student = getActiveStudent(studentId);
        List<AcademicSemesterRecord> records = semesterRecordRepository
                .findByStudentStudentIdAndStatusInOrderByAcademicYearDescSemesterNoDesc(studentId, STUDENT_VISIBLE_STATUSES);

        BigDecimal latest = records.isEmpty() ? BigDecimal.ZERO : safeScale(records.get(0).getAcademicScore());
        BigDecimal overall = computeOverallAcademicScore(records, true);

        List<AcademicSemesterAggregateItemResponse> semesters = records.stream()
                .map(record -> new AcademicSemesterAggregateItemResponse(
                        record.getSemesterNo(),
                        record.getAcademicYear(),
                        safeScale(record.getAcademicScore()),
                        record.getTotalCredits(),
                        record.getStatus()))
                .toList();

        return new AcademicStudentAggregateResponse(
                student.getStudentId(),
                student.getFullName(),
            normalizeDepartmentCode(student.getDepartment()),
                student.getGraduationYear(),
                latest,
                overall,
                semesters
        );
    }

    private void validateSubjects(List<AcademicSubjectUpsertRequest> subjects) {
        Set<String> seenCodes = new HashSet<>();
        for (AcademicSubjectUpsertRequest subject : subjects) {
            String key = subject.subjectCode().trim().toUpperCase(Locale.ROOT);
            if (!seenCodes.add(key)) {
                throw new BadRequestException("Duplicate subject code in request: " + subject.subjectCode());
            }
        }
    }

    private Student getActiveStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        if (!Boolean.TRUE.equals(student.getIsActive())) {
            throw new BadRequestException("Student is inactive");
        }
        return student;
    }

    private void ensureMentorCanAccessStudent(FacultyMentor mentor, Long studentId) {
        Student student = getActiveStudent(studentId);
        boolean hasAccess;
        if (student.getClassSection() != null && mentor.getClassSection() != null) {
            hasAccess = student.getClassSection().getId().equals(mentor.getClassSection().getId());
        } else {
            String mentorDepartment = requireMentorDepartment(mentor);
            String studentDepartment = normalizeDepartmentCode(student.getDepartment());
            if (studentDepartment == null) {
                throw new BadRequestException("Student department is not configured");
            }
            hasAccess = mentorDepartment.equalsIgnoreCase(studentDepartment);
        }

        if (!hasAccess) {
            throw new UnauthorizedException("You can only access students from your department");
        }
    }

    private String requireMentorDepartment(FacultyMentor mentor) {
        String mentorDepartment = normalizeDepartmentCode(mentor.getDepartment());
        if (mentorDepartment == null) {
            throw new BadRequestException("Mentor department is not configured");
        }
        return mentorDepartment;
    }

    private String normalizeDepartmentCode(String rawDepartment) {
        String trimmed = trimToNull(rawDepartment);
        if (trimmed == null) {
            return null;
        }
        return departmentCatalogService.normalizeToCodeOrSameUppercase(trimmed);
    }

    private MentorAcademicMatrixRowResponse buildMentorMatrixRow(Student student,
                                                                 Integer semesterNo,
                                                                 Integer academicYear,
                                                                 List<SemesterSubjectTemplate> templates) {
        AcademicSemesterRecord semesterRecord = getOrCreateSemesterRecord(student, semesterNo, academicYear);

        List<AcademicSubjectRecord> existingSubjects = subjectRecordRepository
                .findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(semesterRecord.getStudentId(), semesterRecord.getSemesterRecordId());
        Map<String, AcademicSubjectRecord> subjectByCode = existingSubjects.stream()
                .collect(Collectors.toMap(
                        subject -> subject.getSubjectCode().toUpperCase(Locale.ROOT),
                        Function.identity(),
                        (left, right) -> left));

        List<MentorAcademicMatrixSubjectResponse> subjects = new ArrayList<>();
        for (SemesterSubjectTemplate template : templates) {
            String templateCode = template.subjectCode().toUpperCase(Locale.ROOT);
            AcademicSubjectRecord subjectRecord = subjectByCode.get(templateCode);
            if (subjectRecord == null) {
                subjectRecord = getOrCreateSubjectRecord(semesterRecord, template);
                subjectByCode.put(templateCode, subjectRecord);
            }

            AcademicMarkEntry markEntry = markEntryRepository
                    .findBySubjectRecordSubjectRecordId(subjectRecord.getSubjectRecordId())
                    .orElse(null);

            subjects.add(new MentorAcademicMatrixSubjectResponse(
                    subjectRecord.getSubjectRecordId(),
                    subjectRecord.getSubjectCode(),
                    subjectRecord.getSubjectName(),
                    subjectRecord.getSubjectType(),
                    subjectRecord.getCredits(),
                    markEntry != null ? nullableScale(markEntry.getCia1()) : null,
                    markEntry != null ? nullableScale(markEntry.getCia2()) : null,
                    markEntry != null ? nullableScale(markEntry.getPracticalExam()) : null,
                    markEntry != null ? nullableScale(markEntry.getFinalExam()) : null,
                    markEntry != null && Boolean.TRUE.equals(markEntry.getAbsentCia1()),
                    markEntry != null && Boolean.TRUE.equals(markEntry.getAbsentCia2()),
                    markEntry != null && Boolean.TRUE.equals(markEntry.getAbsentPractical()),
                    markEntry != null && Boolean.TRUE.equals(markEntry.getAbsentFinal()),
                    markEntry != null ? markEntry.getRemarks() : null,
                    markEntry != null ? safeScale(markEntry.getSubjectTotal()) : BigDecimal.ZERO
            ));
        }

        return new MentorAcademicMatrixRowResponse(
                student.getStudentId(),
                student.getFullName(),
                student.getCollegeRollNo(),
            normalizeDepartmentCode(student.getDepartment()),
                student.getGraduationYear(),
                semesterRecord.getSemesterRecordId(),
                semesterRecord.getStatus(),
                subjects
        );
    }

    private List<SemesterSubjectTemplate> getSemesterTemplates(Integer semesterNo) {
        List<SemesterSubjectTemplate> templates = SEMESTER_SUBJECT_TEMPLATES.get(semesterNo);
        if (templates == null || templates.isEmpty()) {
            throw new BadRequestException("No subject template configured for semester " + semesterNo);
        }
        return templates;
    }

    private SemesterSubjectTemplate getTemplateForSubject(List<SemesterSubjectTemplate> templates, String subjectCode) {
        if (subjectCode == null || subjectCode.isBlank()) {
            throw new BadRequestException("Subject code is required");
        }

        String normalizedCode = subjectCode.trim().toUpperCase(Locale.ROOT);
        return templates.stream()
                .filter(template -> template.subjectCode().equalsIgnoreCase(normalizedCode))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Subject code not configured for selected semester: " + subjectCode));
    }

    private AcademicSemesterRecord getOrCreateSemesterRecord(Student student,
                                                             Integer semesterNo,
                                                             Integer academicYear) {
        return semesterRecordRepository
                .findByStudentStudentIdAndSemesterNoAndAcademicYear(student.getStudentId(), semesterNo, academicYear)
                .map(existing -> {
                    if (existing.getRegulation() == null || existing.getRegulation().isBlank()) {
                        existing.setRegulation(DEFAULT_REGULATION);
                    }
                    if (existing.getSchemeName() == null || existing.getSchemeName().isBlank()) {
                        existing.setSchemeName(DEFAULT_SCHEME_NAME);
                    }
                    if (existing.getStatus() == null || existing.getStatus().isBlank()) {
                        existing.setStatus(AcademicRecordStatus.DRAFT.getValue());
                    }
                    return semesterRecordRepository.save(existing);
                })
                .orElseGet(() -> {
                    AcademicSemesterRecord created = new AcademicSemesterRecord();
                    created.setStudent(student);
                    created.setSemesterNo(semesterNo);
                    created.setAcademicYear(academicYear);
                    created.setRegulation(DEFAULT_REGULATION);
                    created.setSchemeName(DEFAULT_SCHEME_NAME);
                    created.setStatus(AcademicRecordStatus.DRAFT.getValue());
                    created.setPublishedBy(null);
                    created.setPublishedAt(null);
                    created.setTotalMarks(BigDecimal.ZERO);
                    created.setTotalCredits(0);
                    created.setAcademicScore(BigDecimal.ZERO);
                    return semesterRecordRepository.save(created);
                });
    }

    private AcademicSubjectRecord getOrCreateSubjectRecord(AcademicSemesterRecord semesterRecord,
                                                           SemesterSubjectTemplate template) {
        return subjectRecordRepository
                .findBySemesterRecordSemesterRecordIdAndSubjectCodeIgnoreCase(
                        semesterRecord.getSemesterRecordId(),
                        template.subjectCode())
                .orElseGet(() -> {
                    AcademicSubjectRecord created = new AcademicSubjectRecord();
                    created.setSemesterRecord(semesterRecord);
                    created.setSubjectCode(template.subjectCode().toUpperCase(Locale.ROOT));
                    created.setSubjectName(template.subjectName());
                    created.setSubjectType(template.subjectType().name());
                    created.setCredits(template.credits());
                    created.setSchemeName(semesterRecord.getSchemeName());
                    return subjectRecordRepository.save(created);
                });
    }

    private AcademicSubjectType parseSubjectType(String rawType) {
        try {
            return AcademicSubjectType.fromValue(rawType);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException(ex.getMessage());
        }
    }

    private AssessmentScheme getActiveScheme(String schemeName, AcademicSubjectType subjectType) {
        return assessmentSchemeRepository
                .findBySchemeNameIgnoreCaseAndSubjectTypeAndIsActiveTrue(schemeName, subjectType.name())
                .orElseThrow(() -> new BadRequestException(
                        "Active assessment scheme not found for scheme=" + schemeName + " and subjectType=" + subjectType.name()));
    }

    private void setMarkFields(AcademicMarkEntry markEntry,
                               BigDecimal cia1,
                               BigDecimal cia2,
                               BigDecimal practicalExam,
                               BigDecimal finalExam,
                               Boolean absentCia1,
                               Boolean absentCia2,
                               Boolean absentPractical,
                               Boolean absentFinal,
                               String remarks,
                               String enteredByEmail) {
        markEntry.setAbsentCia1(Boolean.TRUE.equals(absentCia1));
        markEntry.setAbsentCia2(Boolean.TRUE.equals(absentCia2));
        markEntry.setAbsentPractical(Boolean.TRUE.equals(absentPractical));
        markEntry.setAbsentFinal(Boolean.TRUE.equals(absentFinal));

        markEntry.setCia1(Boolean.TRUE.equals(markEntry.getAbsentCia1()) ? null : cia1);
        markEntry.setCia2(Boolean.TRUE.equals(markEntry.getAbsentCia2()) ? null : cia2);
        markEntry.setPracticalExam(Boolean.TRUE.equals(markEntry.getAbsentPractical()) ? null : practicalExam);
        markEntry.setFinalExam(Boolean.TRUE.equals(markEntry.getAbsentFinal()) ? null : finalExam);

        markEntry.setRemarks(trimToNull(remarks));
        markEntry.setEnteredBy(enteredByEmail);
    }

    private void validateMarkEntry(AcademicSubjectRecord subjectRecord,
                                   AcademicMarkEntry markEntry,
                                   AssessmentScheme scheme,
                                   boolean requireComplete) {
        AcademicSubjectType subjectType = parseSubjectType(subjectRecord.getSubjectType());

        validateComponent("CIA 1", markEntry.getCia1(), markEntry.getAbsentCia1(), CIA_EXAM_MAX, requireComplete);
        validateComponent("CIA 2", markEntry.getCia2(), markEntry.getAbsentCia2(), CIA_EXAM_MAX, requireComplete);
        validateComponent("Final Exam", markEntry.getFinalExam(), markEntry.getAbsentFinal(), FINAL_EXAM_MAX, requireComplete);

        if (subjectType == AcademicSubjectType.THEORY) {
            if (markEntry.getPracticalExam() != null) {
                throw new BadRequestException("Practical exam mark is not applicable for theory subjects");
            }
        } else {
            validateComponent("Practical Exam",
                    markEntry.getPracticalExam(),
                    markEntry.getAbsentPractical(),
                    PRACTICAL_EXAM_MAX,
                    requireComplete);
        }
    }

    private void validateComponent(String label,
                                   BigDecimal value,
                                   Boolean absent,
                                   BigDecimal maxAllowed,
                                   boolean requireComplete) {
        BigDecimal safeMax = maxAllowed != null ? maxAllowed : BigDecimal.ZERO;
        boolean isAbsent = Boolean.TRUE.equals(absent);

        if (value != null && value.compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException(label + " cannot be negative");
        }

        if (value != null && value.compareTo(safeMax) > 0) {
            throw new BadRequestException(label + " exceeds configured maximum of " + safeMax);
        }

        if (requireComplete && safeMax.compareTo(BigDecimal.ZERO) > 0 && !isAbsent && value == null) {
            throw new BadRequestException(label + " is required before publishing");
        }
    }

    private BigDecimal computeSubjectTotal(AcademicMarkEntry markEntry, AssessmentScheme scheme) {
        BigDecimal totalWeight = positive(scheme.getCia1Weight())
                .add(positive(scheme.getCia2Weight()))
                .add(positive(scheme.getPracticalWeight()))
                .add(positive(scheme.getFinalWeight()));

        if (totalWeight.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Invalid assessment scheme: total weight must be greater than zero");
        }

        BigDecimal weighted = componentContribution(markEntry.getCia1(), markEntry.getAbsentCia1(), CIA_EXAM_MAX, scheme.getCia1Weight())
            .add(componentContribution(markEntry.getCia2(), markEntry.getAbsentCia2(), CIA_EXAM_MAX, scheme.getCia2Weight()))
            .add(componentContribution(markEntry.getPracticalExam(), markEntry.getAbsentPractical(), PRACTICAL_EXAM_MAX, scheme.getPracticalWeight()))
            .add(componentContribution(markEntry.getFinalExam(), markEntry.getAbsentFinal(), FINAL_EXAM_MAX, scheme.getFinalWeight()));

        BigDecimal normalized = weighted
                .multiply(BigDecimal.valueOf(100))
                .divide(totalWeight, 4, RoundingMode.HALF_UP);
        return safeScale(normalized);
    }

    private BigDecimal componentContribution(BigDecimal value,
                                             Boolean absent,
                                             BigDecimal max,
                                             BigDecimal weight) {
        BigDecimal safeWeight = positive(weight);
        BigDecimal safeMax = positive(max);
        if (safeWeight.compareTo(BigDecimal.ZERO) == 0 || safeMax.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        if (Boolean.TRUE.equals(absent)) {
            return BigDecimal.ZERO;
        }

        BigDecimal effective = value != null ? value : BigDecimal.ZERO;
        return effective
                .divide(safeMax, 6, RoundingMode.HALF_UP)
                .multiply(safeWeight);
    }

    private void recomputeSemesterMetrics(AcademicSemesterRecord semesterRecord) {
        List<AcademicSubjectRecord> subjects = subjectRecordRepository
                .findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(semesterRecord.getStudentId(), semesterRecord.getSemesterRecordId());
        if (subjects.isEmpty()) {
            semesterRecord.setTotalCredits(0);
            semesterRecord.setTotalMarks(BigDecimal.ZERO);
            semesterRecord.setAcademicScore(BigDecimal.ZERO);
            return;
        }

        Map<Long, AcademicMarkEntry> marksBySubjectId = markEntryRepository
                .findBySubjectRecordSemesterRecordSemesterRecordId(semesterRecord.getStudentId(), semesterRecord.getSemesterRecordId())
                .stream()
                .collect(Collectors.toMap(m -> m.getSubjectRecord().getSubjectRecordId(), Function.identity()));

        int totalCredits = 0;
        BigDecimal marksSum = BigDecimal.ZERO;
        BigDecimal weightedScoreSum = BigDecimal.ZERO;

        for (AcademicSubjectRecord subject : subjects) {
            AcademicMarkEntry markEntry = marksBySubjectId.get(subject.getSubjectRecordId());
            BigDecimal subjectTotal = markEntry != null ? safeScale(markEntry.getSubjectTotal()) : BigDecimal.ZERO;
            int credits = subject.getCredits() != null ? subject.getCredits() : 0;

            marksSum = marksSum.add(subjectTotal);
            weightedScoreSum = weightedScoreSum.add(subjectTotal.multiply(BigDecimal.valueOf(credits)));
            totalCredits += credits;
        }

        BigDecimal semesterScore = totalCredits > 0
                ? weightedScoreSum.divide(BigDecimal.valueOf(totalCredits), 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        semesterRecord.setTotalCredits(totalCredits);
        semesterRecord.setTotalMarks(safeScale(marksSum));
        semesterRecord.setAcademicScore(safeScale(semesterScore));
    }

    private void assertStatus(AcademicSemesterRecord semesterRecord,
                              AcademicRecordStatus expected,
                              String messageIfInvalid) {
        AcademicRecordStatus actual = AcademicRecordStatus.fromValue(semesterRecord.getStatus());
        if (actual != expected) {
            throw new BadRequestException(messageIfInvalid);
        }
    }

    private AcademicOverviewResponse toOverview(Student student,
                                                List<AcademicSemesterRecord> records,
                                                boolean recordsAreStudentVisibleOnly) {
        BigDecimal overallScore = computeOverallAcademicScore(records, recordsAreStudentVisibleOnly);
        List<AcademicSemesterSummaryResponse> summaries = records.stream()
                .map(this::toSummary)
                .toList();
        return new AcademicOverviewResponse(student.getStudentId(), student.getFullName(), overallScore, summaries);
    }

    private BigDecimal computeOverallAcademicScore(List<AcademicSemesterRecord> records,
                                                   boolean recordsAreStudentVisibleOnly) {
        Collection<AcademicSemesterRecord> recordsForCalculation = records;
        if (!recordsAreStudentVisibleOnly) {
            recordsForCalculation = records.stream()
                    .filter(r -> STUDENT_VISIBLE_STATUSES.contains(r.getStatus()))
                    .toList();
        }

        BigDecimal weighted = BigDecimal.ZERO;
        int totalCredits = 0;
        for (AcademicSemesterRecord record : recordsForCalculation) {
            int credits = record.getTotalCredits() != null ? record.getTotalCredits() : 0;
            if (credits <= 0) {
                continue;
            }
            weighted = weighted.add(safeScale(record.getAcademicScore()).multiply(BigDecimal.valueOf(credits)));
            totalCredits += credits;
        }

        if (totalCredits == 0) {
            return BigDecimal.ZERO;
        }
        return safeScale(weighted.divide(BigDecimal.valueOf(totalCredits), 4, RoundingMode.HALF_UP));
    }

    private AcademicSemesterDetailResponse toDetail(AcademicSemesterRecord semesterRecord) {
        List<AcademicSubjectRecord> subjects = subjectRecordRepository
                .findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(semesterRecord.getStudentId(), semesterRecord.getSemesterRecordId());
        List<AcademicMarkEntry> markEntries = markEntryRepository
                .findBySubjectRecordSemesterRecordSemesterRecordId(semesterRecord.getStudentId(), semesterRecord.getSemesterRecordId());

        Map<Long, AcademicMarkEntry> marksBySubjectId = markEntries.stream()
                .collect(Collectors.toMap(m -> m.getSubjectRecord().getSubjectRecordId(), Function.identity()));

        Map<String, AssessmentScheme> schemeCache = new HashMap<>();
        List<AcademicSubjectRecordResponse> subjectResponses = new ArrayList<>();

        for (AcademicSubjectRecord subject : subjects) {
            AcademicMarkEntry markEntry = marksBySubjectId.get(subject.getSubjectRecordId());
            AssessmentScheme scheme = resolveSchemeWithCache(schemeCache, subject.getSchemeName(), subject.getSubjectType());
            subjectResponses.add(toSubjectResponse(subject, markEntry, scheme));
        }

        return new AcademicSemesterDetailResponse(toSummary(semesterRecord), subjectResponses);
    }

    private AssessmentScheme resolveSchemeWithCache(Map<String, AssessmentScheme> cache,
                                                    String schemeName,
                                                    String subjectType) {
        String cacheKey = schemeName + "|" + subjectType;
        if (cache.containsKey(cacheKey)) {
            return cache.get(cacheKey);
        }

        AssessmentScheme scheme = getActiveScheme(schemeName, parseSubjectType(subjectType));
        cache.put(cacheKey, scheme);
        return scheme;
    }

    private AcademicSemesterSummaryResponse toSummary(AcademicSemesterRecord record) {
        return new AcademicSemesterSummaryResponse(
                record.getSemesterRecordId(),
                record.getSemesterNo(),
                record.getAcademicYear(),
                record.getRegulation(),
                record.getSchemeName(),
                record.getStatus(),
                safeScale(record.getTotalMarks()),
                record.getTotalCredits(),
                safeScale(record.getAcademicScore()),
                record.getPublishedBy(),
                record.getPublishedAt(),
                record.getUpdatedAt()
        );
    }

    private AcademicSubjectRecordResponse toSubjectResponse(AcademicSubjectRecord subject,
                                                            AcademicMarkEntry markEntry,
                                                            AssessmentScheme scheme) {
        AcademicSubjectType subjectType = parseSubjectType(subject.getSubjectType());
        BigDecimal practicalMax = subjectType == AcademicSubjectType.THEORY
            ? BigDecimal.ZERO
            : PRACTICAL_EXAM_MAX;

        return new AcademicSubjectRecordResponse(
                subject.getSubjectRecordId(),
                subject.getSubjectCode(),
                subject.getSubjectName(),
                subject.getSubjectType(),
                subject.getCredits(),
                subject.getSchemeName(),
                markEntry != null ? safeScale(markEntry.getCia1()) : null,
                markEntry != null ? safeScale(markEntry.getCia2()) : null,
                markEntry != null ? safeScale(markEntry.getPracticalExam()) : null,
                markEntry != null ? safeScale(markEntry.getFinalExam()) : null,
                markEntry != null && Boolean.TRUE.equals(markEntry.getAbsentCia1()),
                markEntry != null && Boolean.TRUE.equals(markEntry.getAbsentCia2()),
                markEntry != null && Boolean.TRUE.equals(markEntry.getAbsentPractical()),
                markEntry != null && Boolean.TRUE.equals(markEntry.getAbsentFinal()),
                markEntry != null ? markEntry.getRemarks() : null,
                markEntry != null ? safeScale(markEntry.getSubjectTotal()) : BigDecimal.ZERO,
                safeScale(CIA_EXAM_MAX),
                safeScale(CIA_EXAM_MAX),
                safeScale(practicalMax),
                safeScale(FINAL_EXAM_MAX),
                safeScale(scheme.getCia1Weight()),
                safeScale(scheme.getCia2Weight()),
                safeScale(scheme.getPracticalWeight()),
                safeScale(scheme.getFinalWeight())
        );
    }

    private void recordAudit(AcademicSemesterRecord semesterRecord,
                             AcademicSubjectRecord subjectRecord,
                             String action,
                             String actorEmail,
                             Object oldPayload,
                             Object newPayload) {
        AcademicMarkAuditLog log = new AcademicMarkAuditLog();
        log.setSemesterRecord(semesterRecord);
        log.setSubjectRecord(subjectRecord);
        log.setAction(action);
        log.setActorEmail(actorEmail);
        log.setOldPayload(toJson(oldPayload));
        log.setNewPayload(toJson(newPayload));
        auditLogRepository.save(log);
    }

    private String toJson(Object payload) {
        if (payload == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException ex) {
            return "{\"serializationError\":true}";
        }
    }

    private BigDecimal safeScale(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal nullableScale(BigDecimal value) {
        if (value == null) {
            return null;
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal positive(BigDecimal value) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        return value;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
