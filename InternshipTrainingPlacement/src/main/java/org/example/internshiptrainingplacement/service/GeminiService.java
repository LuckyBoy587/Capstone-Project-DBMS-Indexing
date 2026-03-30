package org.example.internshiptrainingplacement.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.genai.Client;
import com.google.genai.types.Blob;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import org.example.internshiptrainingplacement.dto.ResumeSkillSuggestion;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Service
public class GeminiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiService.class);

    @Value("${app.gemini.api-key}")
    private String apiKey;

    @Value("${app.gemini.model}")
    private String model;

    private final ObjectMapper objectMapper;
    private String skillsCatalogJson;
    private Client client;

    public GeminiService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    private void init() {
        log.info("[Gemini] Initializing Gemini SDK client, model={}", model);
        this.client = Client.builder().apiKey(apiKey).build();

        try {
            ClassPathResource resource = new ClassPathResource("internship_skills.json");
            skillsCatalogJson = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            log.info("[Gemini] Skills catalog loaded ({} bytes)", skillsCatalogJson.length());
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load internship_skills.json from classpath", e);
        }
    }

    public List<ResumeSkillSuggestion> extractSkillsFromResume(byte[] resumeData, String mimeType) {
        log.info("[Gemini] extractSkillsFromResume — mimeType={}, resumeSize={} bytes", mimeType, resumeData != null ? resumeData.length : 0);

        if (!"application/pdf".equals(mimeType)) {
            log.warn("[Gemini] Unsupported mimeType: {}", mimeType);
            throw new BadRequestException("Only PDF resumes are supported for skill extraction");
        }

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

        try {
            Part pdfPart = Part.builder()
                    .inlineData(Blob.builder()
                            .mimeType(mimeType)
                            .data(resumeData)
                            .build())
                    .build();

            Part textPart = Part.builder()
                    .text(prompt)
                    .build();

            Content content = Content.builder()
                    .role("user")
                    .parts(List.of(pdfPart, textPart))
                    .build();

            GenerateContentConfig config = GenerateContentConfig.builder()
                    .temperature(0.1f)
                    .responseMimeType("application/json")
                    .build();

            log.info("[Gemini] Sending request to model={}", model);
            GenerateContentResponse response = client.models.generateContent(model, content, config);

            String text = response.text();
            log.info("[Gemini] Raw response text: {}", text);

            return parseSkills(text);

        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            log.error("[Gemini] Error calling Gemini SDK", e);
            throw new RuntimeException("Failed to extract skills via Gemini: " + e.getMessage(), e);
        }
    }

    private List<ResumeSkillSuggestion> parseSkills(String text) {
        log.info("[Gemini] Parsing skill suggestions...");
        try {
            if (text == null || text.isBlank()) {
                log.warn("[Gemini] Empty response text");
                return Collections.emptyList();
            }

            // Strip markdown code fences if present
            text = text.trim();
            if (text.startsWith("```")) {
                text = text.replaceAll("^```[a-z]*\\n?", "").replaceAll("```$", "").trim();
                log.debug("[Gemini] Stripped code fences, text now: {}", text);
            }

            List<ResumeSkillSuggestion> suggestions = objectMapper.readValue(
                    text, new TypeReference<List<ResumeSkillSuggestion>>() {}
            );

            List<ResumeSkillSuggestion> result = suggestions.stream()
                    .filter(s -> s.skillName() != null && s.category() != null)
                    .map(s -> new ResumeSkillSuggestion(
                            s.skillName().trim(),
                            s.category().trim(),
                            Math.max(1, Math.min(3, s.proficiencyLevel() == null ? 1 : s.proficiencyLevel()))
                    ))
                    .toList();

            log.info("[Gemini] Parsed {} suggestions", result.size());
            return result;

        } catch (Exception e) {
            log.error("[Gemini] Failed to parse response: {}", text, e);
            return Collections.emptyList();
        }
    }
}
