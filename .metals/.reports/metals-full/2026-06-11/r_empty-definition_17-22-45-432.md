error id: file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/service/ReviewService.java:_empty_/MediaType#APPLICATION_JSON#
file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/service/ReviewService.java
empty definition using pc, found symbol in pc: _empty_/MediaType#APPLICATION_JSON#
empty definition using semanticdb
empty definition using fallback
non-local guesses:

offset: 5652
uri: file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/service/ReviewService.java
text:
```scala
package edu.depaul.se331.chatbot.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.depaul.se331.chatbot.model.ChatMessage;
import edu.depaul.se331.chatbot.model.ReviewResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReviewService {

    @Value("${openrouter.api.key}")
    private String apiKey;

    @Value("${openrouter.api.url}")
    private String apiUrl;

    @Value("${openrouter.model}")
    private String model;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private static final int MAX_FILE_CHARS = 12_000; 

    private static final String SYSTEM_PROMPT = """
            You are an expert Java code reviewer. Your job is to review Java source code
            for bugs, style issues, and adherence to best practices.

            You MUST respond with ONLY a valid JSON object — no markdown fences, no preamble,
            no explanation outside the JSON. The object must have exactly these fields:

            {
              "overallScore": <integer 1-10>,
              "summary": "<2-3 sentence overall assessment>",
              "bugs": ["<specific bug description with line hint if possible>", ...],
              "styleIssues": ["<style violation>", ...],
              "bestPractices": ["<best practice suggestion>", ...],
              "positives": ["<something done well>", ...]
            }

            Rules:
            - overallScore: 1 = broken/dangerous, 5 = average student code, 10 = production-ready
            - Each list may be empty ([]) if there is nothing to report in that category
            - Keep each item concise — one sentence per item
            - Reference line numbers when you can identify them
            - Focus on Java-specific issues: null safety, resource leaks, exception handling,
              naming conventions, SOLID principles, use of Java APIs
            """;

    private static final String USER_PROMPT_TEMPLATE = """
            Please review the following Java file named "%s":

            ```java
            %s
            ```
            """;

    public ReviewService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.objectMapper = new ObjectMapper();
    }

 
    public ReviewResponse review(String filename, String sourceCode) {

        String code = sourceCode.length() > MAX_FILE_CHARS
                ? sourceCode.substring(0, MAX_FILE_CHARS) + "\n// ... (truncated)"
                : sourceCode;

        String userMessage = USER_PROMPT_TEMPLATE.formatted(filename, code);

        List<ChatMessage> messages = List.of(
            new ChatMessage("system", SYSTEM_PROMPT),
            new ChatMessage("user",   userMessage)
        );

        String raw = callOpenRouter(messages);
        return parseReview(filename, raw);
    }


    private String callOpenRouter(List<ChatMessage> messages) {
        Map<String, Object> body = new HashMap<>();
        body.put("model",       model);
        body.put("messages",    messages);
        body.put("temperature", 0.2);  

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(body, buildHeaders());

        final int maxAttempts = 4;
        long delayMs = 1_000L;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                ResponseEntity<JsonNode> response =
                        restTemplate.postForEntity(apiUrl, request, JsonNode.class);
                JsonNode content = response.getBody()
                        .path("choices").path(0)
                        .path("message").path("content");
                return content.isMissingNode() ? "" : content.asText();

            } catch (HttpStatusCodeException e) {
                if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS && attempt < maxAttempts) {
                    try { Thread.sleep(delayMs); } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return "";
                    }
                    delayMs *= 2;
                    continue;
                }
                return "";
            } catch (Exception e) {
                return "";
            }
        }
        return "";
    }

    private ReviewResponse parseReview(String filename, String raw) {
        if (raw == null || raw.isBlank()) {
            return ReviewResponse.error(filename, "Empty response from API.");
        }

        String json = raw.strip();
        if (json.startsWith("```")) {
            int start = json.indexOf('\n');
            int end   = json.lastIndexOf("```");
            if (start != -1 && end > start) {
                json = json.substring(start + 1, end).strip();
            }
        }

        try {
            ReviewResponse result = objectMapper.readValue(json, ReviewResponse.class);
            result.setFilename(filename);
            return result;
        } catch (Exception e) {

            return ReviewResponse.error(filename,
                "Could not parse structured response. Raw reply: " + raw);
        }
    }

    private HttpHeaders buildHeaders() {
        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(apiKey);
        h.setContentType(MediaType.APPLICATION_JSON@@);
        h.set("HTTP-Referer", "http://localhost:8080");
        h.set("X-Title",      "SE331 Chatbot");
        return h;
    }
}
```


#### Short summary: 

empty definition using pc, found symbol in pc: _empty_/MediaType#APPLICATION_JSON#