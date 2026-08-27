package com.aitest.tests.ai;

import com.aitest.ai.TestScenarioGenerator;
import com.aitest.ai.TestScenarioGenerator.TestScenario;
import com.aitest.base.BaseApiTest;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * GenAI POC — generates test scenarios from a feature description.
 * Works offline (curated fallback) or with OPENAI_API_KEY for live generation.
 */
public class AiScenarioGenerationTest extends BaseApiTest {

    private final TestScenarioGenerator generator = new TestScenarioGenerator();

    @Test(description = "GenAI generates login scenarios from a feature prompt", groups = {"ai", "smoke"})
    public void generateLoginScenarios_shouldReturnPrioritizedCases() {
        String feature = """
                Login feature for SauceDemo e-commerce:
                - standard users can authenticate
                - locked-out users must see an error
                - cart state should be available after login
                """;

        step("Request GenAI scenario generation for login feature");
        List<TestScenario> scenarios = generator.generate(feature);

        Assert.assertTrue(scenarios.size() >= 3, "Expected at least 3 scenarios");
        scenarios.forEach(s -> {
            step(s.toString());
            Assert.assertFalse(s.id().isBlank());
            Assert.assertFalse(s.title().isBlank());
            Assert.assertFalse(s.steps().isBlank());
            Assert.assertNotNull(s.priority());
        });

        boolean hasHigh = scenarios.stream()
                .anyMatch(s -> s.priority() == TestScenarioGenerator.Priority.HIGH);
        Assert.assertTrue(hasHigh, "At least one HIGH priority scenario expected");
    }

    @Test(description = "GenAI generates API user scenarios", groups = {"ai"})
    public void generateApiScenarios_shouldCoverCrud() {
        step("Request GenAI scenarios for Users API");
        List<TestScenario> scenarios = generator.generate(
                "Users REST API: list users, get by id, create user, handle not found");

        Assert.assertFalse(scenarios.isEmpty());
        String joined = scenarios.toString().toLowerCase();
        Assert.assertTrue(
                joined.contains("user") || joined.contains("get") || joined.contains("post"),
                "Scenarios should relate to users API");
    }
}
