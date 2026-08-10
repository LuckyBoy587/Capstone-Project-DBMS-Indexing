package org.example.internshiptrainingplacement.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
public class EmbeddingService {

    private static final Logger log = LoggerFactory.getLogger(EmbeddingService.class);

    @Value("${app.embedding.api-url:https://itp-resume-microservice-8cc32d0d0e54.herokuapp.com/embed}")
    private String embeddingApiUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public float[] generateEmbedding(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Text cannot be empty for embedding generation");
        }

        try {
            log.info("[EmbeddingService] Requesting embedding for text length {}", text.length());
            Map<String, String> request = Map.of("text", text);
            EmbeddingResponse response = restTemplate.postForObject(embeddingApiUrl, request, EmbeddingResponse.class);
            if (response != null && response.embedding != null && response.embedding.length == 384) {
                return response.embedding;
            }
        } catch (Exception e) {
            log.warn("[EmbeddingService] Remote embedding service call failed ({}), generating fallback pseudo-embedding", e.getMessage());
        }

        return generateDeterministicVector(text, 384);
    }

    private float[] generateDeterministicVector(String text, int dim) {
        float[] vec = new float[dim];
        String[] words = text.toLowerCase().split("\\W+");
        for (String word : words) {
            if (word.isEmpty()) continue;
            int hash = Math.abs(word.hashCode());
            vec[hash % dim] += 1.0f;
        }
        float norm = 0.0f;
        for (float v : vec) norm += v * v;
        norm = (float) Math.sqrt(norm);
        if (norm > 0) {
            for (int i = 0; i < dim; i++) vec[i] /= norm;
        }
        return vec;
    }

    public static class EmbeddingResponse {
        public float[] embedding;
    }
}
