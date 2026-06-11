error id: file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/test/java/edu/depaul/se331/chatbot/ReviewServiceTest.java:_empty_/RestTemplate#postForEntity#
file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/test/java/edu/depaul/se331/chatbot/ReviewServiceTest.java
empty definition using pc, found symbol in pc: _empty_/RestTemplate#postForEntity#
empty definition using semanticdb
empty definition using fallback
non-local guesses:

offset: 7007
uri: file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/test/java/edu/depaul/se331/chatbot/ReviewServiceTest.java
text:
```scala
package edu.depaul.se331.chatbot;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import edu.depaul.se331.chatbot.model.ReviewResponse;
import edu.depaul.se331.chatbot.service.ReviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ReviewServiceTest {

    private RestTemplate restTemplate;
    private ReviewService service;
    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setUp() throws Exception {
        restTemplate = mock(RestTemplate.class);
        service      = new ReviewService(restTemplate);
        setField(service, "apiKey",  "test-key");
        setField(service, "apiUrl",  "http://mock-api");
        setField(service, "model",   "test-model");
    }

    // ── Happy path ─────────────────────────────────────────────

    @Test
    void review_parsesWellFormedJsonResponse() throws Exception {
        stubLlmContent("""
                {
                  "overallScore": 7,
                  "summary": "Good code overall.",
                  "bugs": ["Possible NPE on line 10"],
                  "styleIssues": ["Variable 'X' should be camelCase"],
                  "bestPractices": ["Consider using Optional"],
                  "positives": ["Short focused methods"]
                }
                """);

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
        stubLlmContent("""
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
                """);

        ReviewResponse result = service.review("Foo.java", "public class Foo {}");

        assertThat(result.getOverallScore()).isEqualTo(5);
        assertThat(result.getBugs()).isEmpty();
    }

    @Test
    void review_emptyListsAreAllowed() throws Exception {
        stubLlmContent("""
                {
                  "overallScore": 9,
                  "summary": "Excellent.",
                  "bugs": [],
                  "styleIssues": [],
                  "bestPractices": [],
                  "positives": ["Clean and readable"]
                }
                """);

        ReviewResponse result = service.review("Perfect.java", "public class Perfect {}");

        assertThat(result.getBugs()).isEmpty();
        assertThat(result.getStyleIssues()).isEmpty();
        assertThat(result.getPositives()).containsExactly("Clean and readable");
    }

    @Test
    void review_setsFilenameOnParsedResponse() throws Exception {
        stubLlmContent("""
                {
                  "overallScore": 6, "summary": "Fine.",
                  "bugs": [], "styleIssues": [], "bestPractices": [], "positives": []
                }
                """);

        ReviewResponse result = service.review("Named.java", "public class Named {}");

        assertThat(result.getFilename()).isEqualTo("Named.java");
    }

    // ── Error / edge cases ─────────────────────────────────────

    @Test
    void review_returnsErrorWhenApiReturnsEmptyString() throws Exception {
        stubLlmContent("");

        ReviewResponse result = service.review("Bad.java", "public class Bad {}");

        assertThat(result.getOverallScore()).isEqualTo(0);
        assertThat(result.getSummary()).contains("Empty response");
    }

    @Test
    void review_returnsErrorWhenLlmReturnsInvalidJson() throws Exception {
        stubLlmContent("Sorry, I cannot review this file.");

        ReviewResponse result = service.review("Broken.java", "public class Broken {}");

        assertThat(result.getOverallScore()).isEqualTo(0);
        assertThat(result.getSummary()).contains("Could not parse");
    }

    @Test
    void review_truncatesOversizedFiles() throws Exception {
        // Build a source string longer than MAX_FILE_CHARS (12_000)
        String bigSource = "// line\n".repeat(2000); // ~16_000 chars

        stubLlmContent("""
                {
                  "overallScore": 5, "summary": "ok",
                  "bugs": [], "styleIssues": [], "bestPractices": [], "positives": []
                }
                """);

        service.review("Big.java", bigSource);

        // Capture the body sent to the API and verify it contains the truncation marker
        @SuppressWarnings("unchecked")
        ArgumentCaptor<org.springframework.http.HttpEntity<java.util.Map<String, Object>>> captor =
                ArgumentCaptor.forClass(org.springframework.http.HttpEntity.class);

        verify(restTemplate).postForEntity(
                eq("http://mock-api"),
                captor.capture(),
                eq(JsonNode.class));

        String bodyStr = captor.getValue().getBody().toString();
        assertThat(bodyStr).contains("truncated");
    }

    // ── Helper ─────────────────────────────────────────────────

    /**
     * Stub RestTemplate to return an OpenAI-shaped JsonNode response
     * whose choices[0].message.content equals the given text.
     *
     * The key fix: explicitly type the ResponseEntity as
     * ResponseEntity<JsonNode> and pass JsonNode.class (not a wildcard)
     * to eq() so Mockito resolves the generic correctly.
     */
    private void stubLlmContent(String content) throws Exception {
        // Build: { "choices": [ { "message": { "content": "<content>" } } ] }
        ObjectNode message = mapper.createObjectNode().put("content", content);
        ObjectNode choice  = mapper.createObjectNode().set("message", message);
        ObjectNode root    = mapper.createObjectNode();
        root.putArray("choices").add(choice);

        // Explicitly typed — this is what fixes the compile error
        ResponseEntity<JsonNode> resp = ResponseEntity.ok((JsonNode) root);

        when(restTemplate.postForEnt@@ity(
                any(String.class),
                any(),
                eq(JsonNode.class)))        // <-- JsonNode.class, not a wildcard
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

empty definition using pc, found symbol in pc: _empty_/RestTemplate#postForEntity#