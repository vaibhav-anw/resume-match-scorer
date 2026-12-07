package com.resumescreener.service;

import com.resumescreener.config.AppProperties;
import com.resumescreener.dto.MatchResult;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.hamcrest.Matchers.containsString;

class GeminiResumeMatcherTest {

    @Test
    void sendsStructuredGeminiRequestAndParsesAssessment() {
        String baseUrl = "https://generativelanguage.googleapis.com/v1beta";
        String apiKey = "test-gemini-key";
        RestClient.Builder restClientBuilder = RestClient.builder().baseUrl(baseUrl);
        MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).build();
        ObjectMapper objectMapper = JsonMapper.builder().build();
        AppProperties properties = new AppProperties(
                new AppProperties.Gemini(apiKey, baseUrl, "gemini-test"),
                new AppProperties.Resume(30_000),
                new AppProperties.Cors(List.of("http://localhost:5173")));
        GeminiResumeMatcher matcher = new GeminiResumeMatcher(properties, objectMapper, restClientBuilder);

        server.expect(requestTo(baseUrl + "/models/gemini-test:generateContent"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("x-goog-api-key", apiKey))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.generationConfig.responseMimeType").value("application/json"))
                .andExpect(jsonPath("$.generationConfig.responseSchema.properties.overallScore.type").value("integer"))
                .andExpect(jsonPath("$.contents[0].parts[0].text", containsString("Java engineer")))
                .andRespond(withSuccess("""
                        {
                          "candidates": [{
                            "content": {
                              "parts": [{
                                "text": "{\\"overallScore\\":87,\\"recommendation\\":\\"STRONG_MATCH\\",\\"summary\\":\\"Relevant experience.\\",\\"matchedSkills\\":[\\"Java\\"],\\"missingSkills\\":[],\\"strengths\\":[\\"Backend experience\\"],\\"concerns\\":[],\\"interviewQuestions\\":[\\"Describe a Java project.\\"]}"
                              }]
                            }
                          }]
                        }
                        """, MediaType.APPLICATION_JSON));

        MatchResult result = matcher.match("Experienced Java developer", "Java engineer");

        assertEquals(87, result.overallScore());
        assertEquals(MatchResult.Recommendation.STRONG_MATCH, result.recommendation());
        assertEquals(List.of("Java"), result.matchedSkills());
        server.verify();
    }
}
