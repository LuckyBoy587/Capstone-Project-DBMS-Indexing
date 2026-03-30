package org.example.internshiptrainingplacement.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.example.internshiptrainingplacement.dto.ResumeSkillSuggestion;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class GeminiService {

    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=";

    @Value("${app.gemini.api-key}")
    private String apiKey;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private String skillsCatalogJson;

    public GeminiService(ObjectMapper objectMapper) {
        this.restTemplate = new RestTemplate();
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    private void loadSkillsCatalog() {
        try {
            ClassPathResource resource = new ClassPathResource("internship_skills.json");
            skillsCatalogJson = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load internship_skills.json from classpath", e);
        }
    }

    public List<ResumeSkillSuggestion> extractSkillsFromResume(byte[] resumeData, String mimeType) {
        if (!"application/pdf".equals(mimeType)) {
            throw new BadRequestException("Only PDF resumes are supported for skill extraction");
        }

        String base64Resume = Base64.getEncoder().encodeToString(resumeData);

        String prompt = """
                Analyze this resume and extract technical skills that match the provided skill catalog.

                SKILL CATALOG (JSON):
                %s

                Rules:
                - Only suggest skills that exactly match a "label" value in the catalog above
                - Use the exact "label" text and the corresponding category "label" for the category field
                - Estimate proficiency: 1=Beginner (mentioned/familiar), 2=Intermediate (used in projects), 3=Advanced (expert/significant experience)
                - Do NOT include skills not present in the catalog
                - Return ONLY a JSON array, no markdown, no explanation

                Output format:
                [{"skillName": "Python", "category": "Programming Languages", "proficiencyLevel": 2}]
                """.formatted(skillsCatalogJson);

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(Map.of(
                        "parts", List.of(
                                Map.of("inline_data", Map.of(
                                        "mime_type", mimeType,
                                        "data", base64Resume
                                )),
                                Map.of("text", prompt)
                        )
                )),
                "generationConfig", Map.of(
                        "temperature", 0.1,
                        "responseMimeType", "application/json"
                )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(
                    GEMINI_URL + apiKey,
                    new HttpEntity<>(requestBody, headers),
                    String.class
            );

            return parseGeminiResponse(response.getBody());
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to call Gemini API: " + e.getMessage(), e);
        }
    }

    private List<ResumeSkillSuggestion> parseGeminiResponse(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            String text = root
                    .path("candidates").get(0)
                    .path("content")
                    .path("parts").get(0)
                    .path("text")
                    .asText();

            // Strip markdown code fences if present
            text = text.trim();
            if (text.startsWith("```")) {
                text = text.replaceAll("^```[a-z]*\\n?", "").replaceAll("```$", "").trim();
            }

            List<ResumeSkillSuggestion> suggestions = objectMapper.readValue(
                    text, new TypeReference<List<ResumeSkillSuggestion>>() {}
            );

            // Clamp proficiency levels to 1-3
            return suggestions.stream()
                    .filter(s -> s.skillName() != null && s.category() != null)
                    .map(s -> new ResumeSkillSuggestion(
                            s.skillName().trim(),
                            s.category().trim(),
                            Math.max(1, Math.min(3, s.proficiencyLevel() == null ? 1 : s.proficiencyLevel()))
                    ))
                    .toList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
