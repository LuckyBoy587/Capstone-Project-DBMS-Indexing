package org.example.internshiptrainingplacement.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.example.internshiptrainingplacement.dto.ResumeSkillSuggestion;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ResumeParserService {

    private static final Logger log = LoggerFactory.getLogger(ResumeParserService.class);

    @Value("${app.parser.api-url:https://itp-resume-microservice-8cc32d0d0e54.herokuapp.com/parse}")
    private String apiUrl;

    private final ObjectMapper objectMapper;
    private SkillTaxonomy taxonomy;

    public ResumeParserService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    private void init() {
        log.info("[ResumeAnalyzer] Initializing and loading skills catalog...");
        try {
            ClassPathResource resource = new ClassPathResource("internship_skills.json");
            String json = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            this.taxonomy = objectMapper.readValue(json, SkillTaxonomy.class);
            log.info("[ResumeAnalyzer] Loaded {} categories", taxonomy.categories.size());
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load internship_skills.json from classpath", e);
        }
    }

    public ResumeParseResult parseResumeFull(String resumeUrl) {
        log.info("[ResumeAnalyzer] parseResumeFull called with URL: {}", resumeUrl);

        if (resumeUrl == null || resumeUrl.trim().isEmpty()) {
            throw new BadRequestException("Resume URL is required for skill extraction");
        }

        RestTemplate restTemplate = new RestTemplate();
        Map<String, String> requestBody = Map.of("url", resumeUrl.trim());

        try {
            log.info("[ResumeAnalyzer] Requesting parse from API: {}", apiUrl);
            String rawJson = restTemplate.postForObject(apiUrl, requestBody, String.class);
            if (rawJson == null || rawJson.trim().isEmpty()) {
                log.warn("[ResumeAnalyzer] Received empty response from parser API");
                return new ResumeParseResult(null, "{}", Collections.emptyList());
            }

            com.fasterxml.jackson.databind.JsonNode root = objectMapper.readTree(rawJson);
            ResumeParserResponse response;
            if (root.has("parsed_resume")) {
                response = objectMapper.treeToValue(root.get("parsed_resume"), ResumeParserResponse.class);
            } else {
                response = objectMapper.readValue(rawJson, ResumeParserResponse.class);
            }
            log.info("[ResumeAnalyzer] Parse successful. Extracting & matching skills...");
            List<ResumeSkillSuggestion> suggestions = matchSkillsToCatalog(response);
            return new ResumeParseResult(response, rawJson, suggestions);

        } catch (Exception e) {
            log.error("[ResumeAnalyzer] Error calling resume parser API", e);
            throw new RuntimeException("Failed to parse resume via Analyzer API: " + e.getMessage(), e);
        }
    }

    public List<ResumeSkillSuggestion> extractSkillsFromResume(String resumeUrl) {
        return parseResumeFull(resumeUrl).suggestions();
    }

    public String constructResumeEmbeddingText(ResumeParserResponse response, List<String> skills) {
        if (response == null) return "";
        String delimiter = " | ";
        StringBuilder sb = new StringBuilder();
        sb.append("Experience Level: ").append(response.experience_level != null ? response.experience_level : "Entry").append(delimiter);

        if (skills != null && !skills.isEmpty()) {
            sb.append("Skills: ").append(String.join(", ", skills)).append(delimiter);
        } else if (response.skills != null && !response.skills.isEmpty()) {
            sb.append("Skills: ").append(String.join(", ", response.skills)).append(delimiter);
        }
        if (response.domains != null && !response.domains.isEmpty()) {
            sb.append("Domains: ").append(String.join(", ", response.domains)).append(delimiter);
        }
        if (response.competencies != null && !response.competencies.isEmpty()) {
            sb.append("Competencies: ").append(String.join(", ", response.competencies)).append(delimiter);
        }
        if (response.projects != null) {
            sb.append("Projects: ");
            for (ProjectItem p : response.projects) {
                if (p == null) continue;
                sb.append("- ").append(p.title != null ? p.title : "").append(": ")
                  .append(p.description != null ? p.description : "");
                if (p.technologies != null && !p.technologies.isEmpty()) {
                    sb.append(" (Tech: ").append(String.join(", ", p.technologies)).append(")");
                }
                sb.append(delimiter);
            }
        }
        if (response.internships != null) {
            sb.append("Internships: ");
            for (InternshipItem i : response.internships) {
                if (i == null) continue;
                sb.append("- ").append(i.role != null ? i.role : "").append(" at ")
                  .append(i.company != null ? i.company : "").append(": ")
                  .append(i.description != null ? i.description : "").append(delimiter);
            }
        }
        return sb.toString().trim();
    }

    public record ResumeParseResult(
            ResumeParserResponse response,
            String rawJson,
            List<ResumeSkillSuggestion> suggestions
    ) {}

    private List<ResumeSkillSuggestion> matchSkillsToCatalog(ResumeParserResponse response) {
        // Collect all potential skill strings
        Set<String> candidates = new LinkedHashSet<>();
        if (response.skills != null) {
            candidates.addAll(response.skills);
        }
        if (response.domains != null) {
            candidates.addAll(response.domains);
        }
        if (response.competencies != null) {
            candidates.addAll(response.competencies);
        }

        // Determine default proficiency based on experience level
        int defaultProficiency = 2;
        if (response.experience_level != null) {
            String expLower = response.experience_level.toLowerCase();
            if (expLower.contains("beginner") || expLower.contains("entry") || expLower.contains("junior")) {
                defaultProficiency = 1;
            } else if (expLower.contains("advanced") || expLower.contains("senior") || expLower.contains("expert")) {
                defaultProficiency = 3;
            }
        }

        Map<String, ResumeSkillSuggestion> uniqueSuggestions = new LinkedHashMap<>();

        for (String candidate : candidates) {
            SkillMatch match = findSkillInCatalog(candidate);
            if (match != null) {
                uniqueSuggestions.putIfAbsent(match.label(), 
                    new ResumeSkillSuggestion(match.label(), match.categoryLabel(), defaultProficiency)
                );
            }
        }

        log.info("[ResumeAnalyzer] Matched {} unique catalog skills out of {} candidates", 
                 uniqueSuggestions.size(), candidates.size());
        return new ArrayList<>(uniqueSuggestions.values());
    }

    private SkillMatch findSkillInCatalog(String rawSkill) {
        if (rawSkill == null || rawSkill.trim().isEmpty()) {
            return null;
        }
        String normalized = rawSkill.trim().toLowerCase().replaceAll("[^a-z0-9]", "");
        if (taxonomy == null || taxonomy.categories == null) {
            return null;
        }
        for (Category category : taxonomy.categories) {
            if (category.skills == null) continue;
            for (SkillItem item : category.skills) {
                if (item.label == null) continue;
                // Exact label match (normalized)
                String labelNorm = item.label.toLowerCase().replaceAll("[^a-z0-9]", "");
                if (normalized.equals(labelNorm)) {
                    return new SkillMatch(item.label, category.label);
                }
                // Alias match
                if (item.aliases != null) {
                    for (String alias : item.aliases) {
                        if (alias == null) continue;
                        String aliasNorm = alias.toLowerCase().replaceAll("[^a-z0-9]", "");
                        if (normalized.equals(aliasNorm)) {
                            return new SkillMatch(item.label, category.label);
                        }
                    }
                }
            }
        }
        return null;
    }

    private record SkillMatch(String label, String categoryLabel) {}

    // Inner classes for parsing catalogs and responses
    public static class SkillTaxonomy {
        public String version;
        public String description;
        public List<Category> categories;
    }

    public static class Category {
        public String id;
        public String label;
        public List<SkillItem> skills;
    }

    public static class SkillItem {
        public String id;
        public String label;
        public List<String> aliases;
    }

    public static class ResumeParserResponse {
        public PersonalDetails personal_details;
        public List<String> skills;
        public List<ProjectItem> projects;
        public List<String> domains;
        public List<String> competencies;
        public List<String> certifications;
        public Double cgpa;
        public List<InternshipItem> internships;
        public String experience_level;
    }

    public static class PersonalDetails {
        public String name;
        public String email;
        public String phone;
        public String github;
        public String linkedin;
    }

    public static class ProjectItem {
        public String title;
        public String description;
        public List<String> technologies;
    }

    public static class InternshipItem {
        public String company;
        public String role;
        public String duration;
        public String description;
    }
}
