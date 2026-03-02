package org.example.internshiptrainingplacement.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class LeetCodeApiService {

    private static final Logger log = LoggerFactory.getLogger(LeetCodeApiService.class);

    private static final String GRAPHQL_URL = "https://leetcode.com/graphql";

    private static final String GITHUB_URL_QUERY = """
query getUserProfile($username: String!) {
    matchedUser(username: $username) {
        username
        githubUrl
    }
}
""";

    private static final String QUERY = """
query getUserProfile($username: String!) {
    matchedUser(username: $username) {
      submissionCalendar
      submitStats {
        acSubmissionNum {
          difficulty
          count
        }
      }
    }
    userContestRanking(username: $username) {
      rating
    }
  }
""";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public LeetCodeApiService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Holds the parsed stats returned from the LeetCode GraphQL API.
     */
    public static class LeetCodeStats {
        public final int easySolvedTotal;
        public final int mediumSolvedTotal;
        public final int hardSolvedTotal;
        public final int currentStreak;
        public final Integer contestRating;
        public final int todaySubmissions;

        public LeetCodeStats(int easySolvedTotal, int mediumSolvedTotal, int hardSolvedTotal,
                             int currentStreak, Integer contestRating, int todaySubmissions) {
            this.easySolvedTotal = easySolvedTotal;
            this.mediumSolvedTotal = mediumSolvedTotal;
            this.hardSolvedTotal = hardSolvedTotal;
            this.currentStreak = currentStreak;
            this.contestRating = contestRating;
            this.todaySubmissions = todaySubmissions;
        }
    }

    /**
     * Calls LeetCode's unofficial GraphQL endpoint and returns parsed stats for the given username.
     *
     * @param username the LeetCode username to fetch
     * @return parsed {@link LeetCodeStats}
     * @throws RuntimeException if the API call fails, returns a non-2xx status,
     *                          returns an errors field, or the response cannot be parsed
     */
    public LeetCodeStats fetchUserStats(String username) {
        log.info("Fetching LeetCode stats for username: {}", username);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Referer", "https://leetcode.com");
        headers.set("Origin", "https://leetcode.com");
        headers.set("User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
        log.debug("HTTP headers prepared for LeetCode API call");

        Map<String, Object> body = Map.of(
                "query", QUERY,
                "variables", Map.of("username", username)
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        ResponseEntity<String> response;
        try {
            log.debug("Sending GraphQL request to LeetCode API: {}", GRAPHQL_URL);
            response = restTemplate.exchange(GRAPHQL_URL, HttpMethod.POST, request, String.class);
            log.debug("LeetCode API returned status: {}", response.getStatusCode());
        } catch (Exception e) {
            log.error("LeetCode API call failed for user '{}': {}", username, e.getMessage(), e);
            throw new RuntimeException(
                    "LeetCode API call failed for user '" + username + "': " + e.getMessage(), e);
        }

        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("LeetCode API returned non-2xx status {} for user '{}'", response.getStatusCode(), username);
            throw new RuntimeException(
                    "LeetCode API returned non-2xx status " + response.getStatusCode() +
                    " for user '" + username + "'");
        }

        String responseBody = response.getBody();
        if (responseBody == null) {
            log.error("LeetCode API returned empty response body for user '{}'", username);
            throw new RuntimeException(
                    "LeetCode API returned an empty response body for user '" + username + "'");
        }

        log.debug("Response received. Parsing response body.");
        return parseResponse(username, responseBody);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private LeetCodeStats parseResponse(String username, String responseBody) {
        log.debug("Parsing LeetCode response for user '{}'. Response length: {} chars", username, responseBody.length());
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            log.debug("Response parsed to JSON. Checking for errors.");

            if (root.has("errors")) {
                log.error("LeetCode GraphQL returned errors for user '{}': {}", username, root.get("errors").toString());
                throw new RuntimeException(
                        "LeetCode API returned errors for user '" + username + "': " +
                        root.get("errors").toString());
            }

            JsonNode data = root.path("data");
            JsonNode matchedUser = data.path("matchedUser");
            if (matchedUser.isMissingNode() || matchedUser.isNull()) {
                log.warn("LeetCode user not found: '{}'", username);
                throw new RuntimeException("LeetCode user not found: '" + username + "'");
            }
            log.debug("matchedUser found for username '{}'", username);

            // Parse per-difficulty accepted submission counts
            int easyTotal = 0;
            int mediumTotal = 0;
            int hardTotal = 0;

            JsonNode acSubmissionNum = matchedUser.path("submitStats").path("acSubmissionNum");
            log.debug("Extracting acSubmissionNum for user '{}'", username);
            if (acSubmissionNum.isArray()) {
                for (JsonNode node : acSubmissionNum) {
                    String difficulty = node.path("difficulty").asText();
                    int count = node.path("count").asInt(0);
                    switch (difficulty) {
                        case "Easy"   -> easyTotal   = count;
                        case "Medium" -> mediumTotal = count;
                        case "Hard"   -> hardTotal   = count;
                        default -> { /* "All" or unknown — skip */ }
                    }
                }
            }
            log.debug("Extracted submission counts: easy={}, medium={}, hard={}", easyTotal, mediumTotal, hardTotal);

            // Parse submission calendar and compute streak
            String calendarJson = matchedUser.path("submissionCalendar").asText("{}");
            log.debug("Parsing submission calendar for user '{}'. Calendar length: {} chars", username, calendarJson.length());
            Map<String, Integer> calendar = objectMapper.readValue(
                    calendarJson, new TypeReference<Map<String, Integer>>() {});
            int streak = computeStreak(calendar);
            log.debug("Computed streak for user '{}': {}", username, streak);

            // Parse today's submission count directly from the calendar
            long todayEpoch = LocalDate.now(ZoneOffset.UTC).atStartOfDay(ZoneOffset.UTC).toEpochSecond();
            int todaySubmissions = calendar.getOrDefault(String.valueOf(todayEpoch), 0);
            log.debug("Today submissions from calendar for user '{}': {}", username, todaySubmissions);

            // Parse contest rating (null for unrated users)
            Integer contestRating = 0;
            JsonNode contestRankingNode = data.path("userContestRanking");
            if (!contestRankingNode.isMissingNode() && !contestRankingNode.isNull()) {
                contestRating = contestRankingNode.path("rating").asInt(0);
                log.debug("userContestRanking found for user '{}'. rating={}", username, contestRating);
            } else {
                log.debug("userContestRanking missing/null for user '{}'. Defaulting rating to 0", username);
            }

            log.debug("Fetched LeetCode stats for '{}': easy={}, medium={}, hard={}, streak={}, rating={}, todaySubmissions={}",
                    username, easyTotal, mediumTotal, hardTotal, streak, contestRating, todaySubmissions);

            return new LeetCodeStats(easyTotal, mediumTotal, hardTotal, streak, contestRating, todaySubmissions);

        } catch (RuntimeException e) {
            log.error("Runtime error parsing LeetCode response for user '{}': {}", username, e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Failed to parse LeetCode API response for user '{}': {}", username, e.getMessage(), e);
            throw new RuntimeException(
                    "Failed to parse LeetCode API response for user '" + username + "': " +
                    e.getMessage(), e);
        }
    }

    /**
     * Walks backwards from today (UTC), counting consecutive days that have at least
     * one submission in the calendar.  If today has no entry yet the day is not over,
     * so the walk starts from yesterday.
     */
    private int computeStreak(Map<String, Integer> calendar) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        long todayEpoch = today.atStartOfDay(ZoneOffset.UTC).toEpochSecond();

        // If today has no entry, the day may not be over — start from yesterday
        LocalDate checkDate = calendar.containsKey(String.valueOf(todayEpoch))
                ? today
                : today.minusDays(1);

        int streak = 0;
        while (true) {
            long epochSecond = checkDate.atStartOfDay(ZoneOffset.UTC).toEpochSecond();
            String key = String.valueOf(epochSecond);
            if (calendar.containsKey(key) && calendar.get(key) > 0) {
                streak++;
                checkDate = checkDate.minusDays(1);
            } else {
                break;
            }
        }
        return streak;
    }

    /**
     * Fetches the GitHub URL associated with a LeetCode username.
     *
     * @param username the LeetCode username
     * @return the GitHub URL, or null if not linked
     */
    public String fetchLeetCodeGithubUrl(String username) {
        log.info("Fetching LeetCode linked GitHub URL for username: {}", username);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Referer", "https://leetcode.com");
        headers.set("Origin", "https://leetcode.com");
        headers.set("User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");

        Map<String, Object> body = Map.of(
                "query", GITHUB_URL_QUERY,
                "variables", Map.of("username", username)
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(GRAPHQL_URL, HttpMethod.POST, request, String.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                if (root.has("errors")) {
                    return null;
                }
                JsonNode githubUrlNode = root.path("data").path("matchedUser").path("githubUrl");
                return githubUrlNode.isMissingNode() || githubUrlNode.isNull() ? null : githubUrlNode.asText();
            }
        } catch (Exception e) {
            log.error("Failed to fetch LeetCode GitHub URL for user '{}': {}", username, e.getMessage());
        }
        return null;
    }
}
