error id: file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/ReviewServiceTest.java:edu/depaul/se331/chatbot/ReviewServiceTest#argThat#
file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/ReviewServiceTest.java
empty definition using pc, found symbol in pc: edu/depaul/se331/chatbot/ReviewServiceTest#argThat#
empty definition using semanticdb
empty definition using fallback
non-local guesses:

offset: 5414
uri: file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/ReviewServiceTest.java
text:
```scala
package edu.depaul.se331.chatbot;

import edu.depaul.se331.chatbot.model.ReviewResponse;
import edu.depaul.se331.chatbot.service.ReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class ReviewServiceTest {

    private RestTemplate restTemplate;
    private ReviewService service;
    private ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setUp() throws Exception {
        restTemplate = mock(RestTemplate.class);
        service = new ReviewService(restTemplate);
        setField(service, "apiKey",  "test-key");
        setField(service, "apiUrl",  "http://mock-api");
        setField(service, "model",   "test-model");
    }

    // ── Happy path ─────────────────────────────────────────────

    @Test
    void review_parsesWellFormedJsonResponse() throws Exception {
        String llmJson = """
                {
                  "overallScore": 7,
                  "summary": "Good code overall.",
                  "bugs": ["Possible NPE on line 10"],
                  "styleIssues": ["Variable 'X' should be camelCase"],
                  "bestPractices": ["Consider using Optional"],
                  "positives": ["Short focused methods"]
                }
                """;

        stubLlmResponse(llmJson);

        ReviewResponse result = service.review("MyClass.java", "public class MyClass {}");

        assertThat(result.getFilename()).isEqualTo("MyClass.java");
        assertThat(result.getOverallScore()).isEqualTo(7);
        assertThat(result.getSummary()).isEqualTo("Good code overall.");
        assertThat(result.getBugs()).containsExactly("Possible NPE on line 10");
        assertThat(result.getStyleIssues()).containsExactly("Variable 'X' should be camelCase");
        assertThat(result.getBestPractices()).containsExactly("Consider using Optional");
        assertThat(result.getPositives()).containsExactly("Short focused methods");
    }

    @Test
    void review_stripsMarkdownFencesBeforeParsing() throws Exception {
        String llmJson = """
                ```json
                {
                  "overallScore": 5,
                  "summary": "Average.",
                  "bugs": [],
                  "styleIssues": [],
                  "bestPractices": [],
                  "positives": []
                }
                ```
                """;

        stubLlmResponse(llmJson);

        ReviewResponse result = service.review("Foo.java", "public class Foo {}");

        assertThat(result.getOverallScore()).isEqualTo(5);
        assertThat(result.getBugs()).isEmpty();
    }

    @Test
    void review_emptyListsAreAllowed() throws Exception {
        String llmJson = """
                {
                  "overallScore": 9,
                  "summary": "Excellent.",
                  "bugs": [],
                  "styleIssues": [],
                  "bestPractices": [],
                  "positives": ["Clean and readable"]
                }
                """;

        stubLlmResponse(llmJson);

        ReviewResponse result = service.review("Perfect.java", "public class Perfect {}");

        assertThat(result.getBugs()).isEmpty();
        assertThat(result.getStyleIssues()).isEmpty();
        assertThat(result.getPositives()).containsExactly("Clean and readable");
    }

    // ── Error / edge cases ─────────────────────────────────────

    @Test
    void review_returnsErrorWhenApiReturnsEmptyString() throws Exception {
        stubLlmResponse("");

        ReviewResponse result = service.review("Bad.java", "public class Bad {}");

        assertThat(result.getOverallScore()).isEqualTo(0);
        assertThat(result.getSummary()).contains("Empty response");
    }

    @Test
    void review_returnsErrorWhenLlmReturnsInvalidJson() throws Exception {
        stubLlmResponse("Sorry, I cannot review this file.");

        ReviewResponse result = service.review("Broken.java", "public class Broken {}");

        assertThat(result.getOverallScore()).isEqualTo(0);
        assertThat(result.getSummary()).contains("Could not parse");
    }

    @Test
    void review_truncatesOversizedFiles() throws Exception {
        // Build a source string longer than MAX_FILE_CHARS (12_000)
        String bigSource = "// line\n".repeat(2000); // ~16_000 chars

        stubLlmResponse("""
                {
                  "overallScore": 5, "summary": "ok",
                  "bugs": [], "styleIssues": [], "bestPractices": [], "positives": []
                }
                """);

        // Capture what was actually sent to the API
        service.review("Big.java", bigSource);

        // Verify postForEntity was called with a body that contains the truncation marker
        verify(restTemplate).postForEntity(
            eq("http://mock-api"),
            a@@rgThat(entity -> {
                String bodyStr = entity.getBody().toString();
                return bodyStr.contains("truncated");
            }),
            eq(com.fasterxml.jackson.databind.JsonNode.class)
        );
    }

    @Test
    void review_setsFilenameOnParsedResponse() throws Exception {
        stubLlmResponse("""
                {
                  "overallScore": 6, "summary": "Fine.",
                  "bugs": [], "styleIssues": [], "bestPractices": [], "positives": []
                }
                """);

        ReviewResponse result = service.review("Named.java", "public class Named {}");
        assertThat(result.getFilename()).isEqualTo("Named.java");
    }

    // ── Helpers ────────────────────────────────────────────────

    /**
     * Stub the RestTemplate to return an OpenAI-shaped response
     * whose content field contains the given text.
     */
    @SuppressWarnings("unchecked")
    private void stubLlmResponse(String content) throws Exception {
        ObjectNode msg      = mapper.createObjectNode().put("content", content);
        ObjectNode choice   = mapper.createObjectNode().set("message", msg);
        ObjectNode root     = mapper.createObjectNode();
        root.putArray("choices").add(choice);

        ResponseEntity<com.fasterxml.jackson.databind.JsonNode> resp =
                ResponseEntity.ok(root);

        when(restTemplate.postForEntity(
                any(String.class), any(), eq(com.fasterxml.jackson.databind.JsonNode.class)))
            .thenReturn(resp);
    }

    private static void setField(Object target, String name, String value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }
}
```


#### Short summary: 

empty definition using pc, found symbol in pc: edu/depaul/se331/chatbot/ReviewServiceTest#argThat#