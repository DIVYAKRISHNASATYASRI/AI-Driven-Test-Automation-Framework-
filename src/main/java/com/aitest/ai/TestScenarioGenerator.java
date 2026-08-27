package com.aitest.ai;

import com.aitest.config.ConfigManager;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * GenAI-assisted test scenario generation.
 * Uses OpenAI when OPENAI_API_KEY is set; otherwise returns curated offline scenarios
 * so the interview demo always runs without paid API credits.
 */
public class TestScenarioGenerator {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    public List<TestScenario> generate(String featureDescription) {
        String apiKey = ConfigManager.get("openai.api.key");
        if (apiKey == null || apiKey.isBlank()) {
            return offlineScenarios(featureDescription);
        }
        try {
            return callOpenAi(featureDescription, apiKey);
        } catch (Exception e) {
            // Demo resilience: never fail the suite solely because GenAI is unreachable
            List<TestScenario> fallback = offlineScenarios(featureDescription);
            fallback.add(0, new TestScenario(
                    "FALLBACK",
                    "GenAI unavailable — using offline scenarios: " + e.getMessage(),
                    "Review GenAI connectivity / API key",
                    Priority.MEDIUM));
            return fallback;
        }
    }

    private List<TestScenario> callOpenAi(String featureDescription, String apiKey) throws Exception {
        String prompt = """
                You are a senior QA engineer. Generate 4 concise test scenarios for this feature.
                Return ONLY a JSON array (no markdown) with objects:
                {"id":"TC-01","title":"...","steps":"...","priority":"HIGH|MEDIUM|LOW"}

                Feature:
                %s
                """.formatted(featureDescription);

        String body = """
                {
                  "model": "%s",
                  "temperature": 0.2,
                  "messages": [
                    {"role": "system", "content": "Return valid JSON only."},
                    {"role": "user", "content": %s}
                  ]
                }
                """.formatted(
                ConfigManager.get("openai.model"),
                MAPPER.writeValueAsString(prompt));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ConfigManager.get("openai.api.url")))
                .timeout(Duration.ofSeconds(45))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 300) {
            throw new IllegalStateException("OpenAI HTTP " + response.statusCode() + ": " + response.body());
        }

        JsonNode root = MAPPER.readTree(response.body());
        String content = root.path("choices").path(0).path("message").path("content").asText();
        content = content.replaceAll("(?s)```json|```", "").trim();

        JsonNode array = MAPPER.readTree(content);
        List<TestScenario> scenarios = new ArrayList<>();
        for (JsonNode node : array) {
            scenarios.add(new TestScenario(
                    node.path("id").asText("TC"),
                    node.path("title").asText(),
                    node.path("steps").asText(),
                    Priority.from(node.path("priority").asText("MEDIUM"))));
        }
        return scenarios;
    }

    private List<TestScenario> offlineScenarios(String featureDescription) {
        String feature = featureDescription.toLowerCase(Locale.ROOT);
        List<TestScenario> scenarios = new ArrayList<>();

        if (feature.contains("login")) {
            scenarios.add(new TestScenario("UI-LOGIN-01", "Valid credentials land on inventory",
                    "Open login → enter standard_user / secret_sauce → assert Products page",
                    Priority.HIGH));
            scenarios.add(new TestScenario("UI-LOGIN-02", "Locked-out user sees error",
                    "Open login → enter locked_out_user → assert error banner text",
                    Priority.HIGH));
            scenarios.add(new TestScenario("UI-LOGIN-03", "Blank password is rejected",
                    "Open login → enter username only → assert validation error",
                    Priority.MEDIUM));
            scenarios.add(new TestScenario("UI-LOGIN-04", "Session persists after cart add",
                    "Login → add backpack → assert cart badge = 1",
                    Priority.MEDIUM));
        } else if (feature.contains("api") || feature.contains("user")) {
            scenarios.add(new TestScenario("API-USER-01", "GET /users returns 200 and data list",
                    "GET /users?page=1 → status 200 → data array not empty",
                    Priority.HIGH));
            scenarios.add(new TestScenario("API-USER-02", "GET /users/{id} returns single user",
                    "GET /users/2 → status 200 → id equals 2",
                    Priority.HIGH));
            scenarios.add(new TestScenario("API-USER-03", "POST /users creates resource",
                    "POST /users with name+job → status 201 → id present",
                    Priority.HIGH));
            scenarios.add(new TestScenario("API-USER-04", "GET unknown user returns 404",
                    "GET /users/9999 → status 404",
                    Priority.MEDIUM));
        } else {
            scenarios.add(new TestScenario("GEN-01", "Happy path for: " + featureDescription,
                    "Execute primary success flow and assert key outcome", Priority.HIGH));
            scenarios.add(new TestScenario("GEN-02", "Negative / invalid input",
                    "Submit invalid data and assert graceful error", Priority.HIGH));
            scenarios.add(new TestScenario("GEN-03", "Authorization boundary",
                    "Attempt action without permission and assert denial", Priority.MEDIUM));
            scenarios.add(new TestScenario("GEN-04", "Data consistency check",
                    "After action, validate UI/API/DB state aligns", Priority.MEDIUM));
        }
        return scenarios;
    }

    public enum Priority {
        HIGH, MEDIUM, LOW;

        static Priority from(String value) {
            try {
                return Priority.valueOf(value.trim().toUpperCase(Locale.ROOT));
            } catch (Exception e) {
                return MEDIUM;
            }
        }
    }

    public record TestScenario(String id, String title, String steps, Priority priority) {
        @Override
        public String toString() {
            return "[%s][%s] %s — %s".formatted(id, priority, title, steps);
        }
    }
}
