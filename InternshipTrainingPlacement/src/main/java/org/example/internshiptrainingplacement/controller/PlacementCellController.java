package org.example.internshiptrainingplacement.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import jakarta.validation.Valid;
import org.example.internshiptrainingplacement.dto.OpportunityCreateRequest;
import org.example.internshiptrainingplacement.entity.Application;
import org.example.internshiptrainingplacement.entity.Company;
import org.example.internshiptrainingplacement.entity.Opportunity;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.ApplicationRepository;
import org.example.internshiptrainingplacement.repository.CompanyRepository;
import org.example.internshiptrainingplacement.repository.OpportunityRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/placement-cell")
public class PlacementCellController {

    private static final Pattern STIPEND_PATTERN = Pattern.compile("(\\d+(?:\\.\\d+)?)");

    private final OpportunityRepository opportunityRepository;
    private final ApplicationRepository applicationRepository;
    private final CompanyRepository companyRepository;

    public PlacementCellController(OpportunityRepository opportunityRepository,
                                   ApplicationRepository applicationRepository,
                                   CompanyRepository companyRepository) {
        this.opportunityRepository = opportunityRepository;
        this.applicationRepository = applicationRepository;
        this.companyRepository = companyRepository;
    }

    @PostMapping("/opportunities")
    @Transactional
    public ResponseEntity<?> createOpportunity(@Valid @RequestBody OpportunityCreateRequest request) {
        Company company = companyRepository.findById(request.companyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + request.companyId()));

        Opportunity opportunity = new Opportunity();
        opportunity.setCompany(company);
        opportunity.setTitle(request.title());
        opportunity.setDescription(request.description());
        opportunity.setStipendRange(request.stipendRange());
        opportunity.setLocation(request.location());
        opportunity.setIsPpoEligible(request.isPpoEligible() != null ? request.isPpoEligible() : Boolean.FALSE);
        opportunity.setMinCgpa(request.minCgpa());
        opportunity.setMinReadinessScore(request.minReadinessScore());
        opportunity.setRequiredSkills(request.requiredSkills());
        opportunity.setDeadline(request.deadline());
        opportunity.setStatus("OPEN");

        Opportunity saved = opportunityRepository.save(opportunity);
        return ResponseEntity.ok(toOpportunityMap(saved));
    }

    @GetMapping("/opportunities")
    @Transactional(readOnly = true)
    public ResponseEntity<?> listOpportunities() {
        List<Map<String, Object>> payload = opportunityRepository
                .findAll(Sort.by(Sort.Direction.DESC, "opportunityId"))
                .stream()
                .map(this::toOpportunityMap)
                .toList();
        return ResponseEntity.ok(payload);
    }

    @GetMapping("/companies")
    @Transactional(readOnly = true)
    public ResponseEntity<?> listCompanies() {
        List<Map<String, Object>> payload = companyRepository.findAll(Sort.by(Sort.Direction.ASC, "companyName"))
                .stream()
                .map(c -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("companyId", c.getCompanyId());
                    m.put("companyName", c.getCompanyName());
                    return m;
                })
                .toList();
        return ResponseEntity.ok(payload);
    }

    @GetMapping("/applications")
    @Transactional(readOnly = true)
    public ResponseEntity<?> listAllApplications() {
        List<Map<String, Object>> payload = applicationRepository
                .findAll(Sort.by(Sort.Direction.DESC, "applicationId"))
                .stream()
                .map(this::toApplicationMap)
                .toList();
        return ResponseEntity.ok(payload);
    }

    @GetMapping("/analytics/stats")
    @Transactional(readOnly = true)
    public ResponseEntity<?> getStats() {
        List<Application> applications = applicationRepository.findAll();
        List<Opportunity> opportunities = opportunityRepository.findAll();
        List<Company> companies = companyRepository.findAll();

        int totalApps = applications.size();
        long selectedCount = applications.stream()
                .filter(a -> "selected".equalsIgnoreCase(a.getStatus()))
                .count();

        double placementRate = totalApps == 0 ? 0.0 : (selectedCount * 100.0) / totalApps;

        String averageStipend = deriveAverageStipend(opportunities);
        String topSkills = deriveTopSkills(opportunities);

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("placementRate", String.format(Locale.US, "%.1f%%", placementRate));
        stats.put("averageStipend", averageStipend);
        stats.put("topSkills", topSkills);
        stats.put("totalApplications", totalApps);
        stats.put("selectedApplications", selectedCount);
        stats.put("activeOpportunities", opportunities.stream().filter(o -> "OPEN".equalsIgnoreCase(o.getStatus())).count());

        return ResponseEntity.ok(stats);
    }

    @PatchMapping("/applications/{id}/verify")
    @Transactional
    public ResponseEntity<?> verifyApplication(@PathVariable Long id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));

        String existingNotes = application.getNotes() == null ? "" : application.getNotes().trim();
        String verifyNote = "Verified by placement cell";
        if (existingNotes.isEmpty()) {
            application.setNotes(verifyNote);
        } else if (!existingNotes.toLowerCase(Locale.ROOT).contains("verified by placement cell")) {
            application.setNotes(existingNotes + " | " + verifyNote);
        }

        Application saved = applicationRepository.save(application);
        return ResponseEntity.ok(toApplicationMap(saved));
    }

    private Map<String, Object> toOpportunityMap(Opportunity o) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("opportunityId", o.getOpportunityId());
        item.put("companyId", o.getCompany() != null ? o.getCompany().getCompanyId() : null);
        item.put("companyName", o.getCompany() != null ? o.getCompany().getCompanyName() : null);
        item.put("industry", o.getCompany() != null ? o.getCompany().getIndustry() : null);
        item.put("websiteUrl", o.getCompany() != null ? o.getCompany().getWebsiteUrl() : null);
        item.put("title", o.getTitle());
        item.put("description", o.getDescription());
        item.put("stipendRange", o.getStipendRange());
        item.put("location", o.getLocation());
        item.put("isPpoEligible", o.getIsPpoEligible());
        item.put("minCgpa", o.getMinCgpa());
        item.put("minReadinessScore", o.getMinReadinessScore());
        item.put("requiredSkills", o.getRequiredSkills());
        item.put("status", o.getStatus());
        item.put("deadline", o.getDeadline());
        item.put("createdAt", o.getCreatedAt());
        return item;
    }

    private Map<String, Object> toApplicationMap(Application a) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("applicationId", a.getApplicationId());
        item.put("studentId", a.getStudent() != null ? a.getStudent().getStudentId() : null);
        item.put("studentName", a.getStudent() != null ? a.getStudent().getFullName() : null);
        item.put("companyId", a.getCompany() != null ? a.getCompany().getCompanyId() : null);
        item.put("companyName", a.getCompany() != null ? a.getCompany().getCompanyName() : null);
        item.put("status", a.getStatus());
        item.put("readinessScoreAtApplication", a.getReadinessScoreAtApply());
        item.put("appliedAt", a.getAppliedAt());
        item.put("updatedAt", a.getUpdatedAt());
        item.put("notes", a.getNotes());
        return item;
    }

    private String deriveTopSkills(List<Opportunity> opportunities) {
        Map<String, Integer> frequency = new LinkedHashMap<>();
        for (Opportunity opportunity : opportunities) {
            if (opportunity.getRequiredSkills() == null || opportunity.getRequiredSkills().isBlank()) {
                continue;
            }
            String[] skills = opportunity.getRequiredSkills().split(",");
            for (String raw : skills) {
                String skill = raw.trim();
                if (!skill.isEmpty()) {
                    frequency.put(skill, frequency.getOrDefault(skill, 0) + 1);
                }
            }
        }

        return frequency.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()))
                .limit(3)
                .map(Map.Entry::getKey)
                .reduce((a, b) -> a + ", " + b)
                .orElse("N/A");
    }

    private String deriveAverageStipend(List<Opportunity> opportunities) {
        List<Double> numbers = new ArrayList<>();
        for (Opportunity opportunity : opportunities) {
            String stipend = opportunity.getStipendRange();
            if (stipend == null) {
                continue;
            }
            Matcher matcher = STIPEND_PATTERN.matcher(stipend.toLowerCase(Locale.ROOT).replace(" ", ""));
            while (matcher.find()) {
                try {
                    numbers.add(Double.parseDouble(matcher.group(1)));
                } catch (NumberFormatException ignored) {
                    // Skip malformed number chunks.
                }
            }
        }

        if (numbers.isEmpty()) {
            return "N/A";
        }

        double avg = numbers.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        return String.format(Locale.US, "~%.1fk", avg);
    }
}
