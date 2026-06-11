error id: file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/service/ChatService.java:org/springframework/web/client/HttpStatusCodeException#
file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/service/ChatService.java
empty definition using pc, found symbol in pc: org/springframework/web/client/HttpStatusCodeException#
empty definition using semanticdb
empty definition using fallback
non-local guesses:

offset: 444
uri: file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/service/ChatService.java
text:
```scala
package edu.depaul.se331.chatbot.service;

import com.fasterxml.jackson.databind.JsonNode;
import edu.depaul.se331.chatbot.model.ChatMessage;
import edu.depaul.se331.chatbot.repository.ChatMessageRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpS@@tatusCodeException;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public class ChatService {

    @Value("${openrouter.api.key}")
    private String apiKey;

    @Value("${openrouter.api.url}")
    private String apiUrl;

    @Value("${openrouter.model}")
    private String model;

    @Value("${chatbot.system.prompt}")
    private String systemPrompt;

    private final RestTemplate            restTemplate;
    private final ChatMessageRepository   repo;

    public ChatService(RestTemplate restTemplate,
                       ChatMessageRepository repo) {
        this.restTemplate = restTemplate;
        this.repo         = repo;
    }

    public String chat(String userMessage, String rawSessionId) {
        String sessionId = resolveSession(rawSessionId);

        repo.save(new ChatMessage(sessionId, "user", userMessage));

        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new ChatMessage("system", systemPrompt));
        messages.addAll(repo.findBySessionIdOrderByIdAsc(sessionId));

        String reply = callOpenRouter(messages);

        repo.save(new ChatMessage(sessionId, "assistant", reply));
        return reply;
    }

    public void resetHistory(String rawSessionId) {
        repo.deleteBySessionId(resolveSession(rawSessionId));
    }

    public List<ChatMessage> getHistory(String rawSessionId) {
        return repo.findBySessionIdOrderByIdAsc(resolveSession(rawSessionId));
    }

   
    public String summarize(String text) {
        String prompt = """
                Please provide a concise TL;DR summary of the following text.

                Text:
                %s
                """.formatted(text);

        List<ChatMessage> messages = List.of(
            new ChatMessage("system",
                "You are a helpful summarization assistant. Return a concise TL;DR."),
            new ChatMessage("user", prompt)
        );

        return callOpenRouter(messages);
    }


    private String resolveSession(String raw) {
        return (raw == null || raw.isBlank()) ? "default" : raw.trim();
    }

    private String callOpenRouter(List<ChatMessage> messages) {
        Map<String, Object> body = new HashMap<>();
        body.put("model",    model);
        body.put("messages", messages);

        HttpEntity<Map<String, Object>> request =
                new HttpEntity<>(body, buildHeaders());

        final int maxAttempts = 4;
        long delayMs = 1_000L;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                ResponseEntity<JsonNode> response =
                        restTemplate.postForEntity(apiUrl, request, JsonNode.class);
                return parseReply(response.getBody());

            } catch (HttpStatusCodeException e) {
                if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                    if (attempt == maxAttempts)
                        return "API Error: 429 Too Many Requests" + e.getResponseBodyAsString();
                    try { Thread.sleep(delayMs); }
                    catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return "API Error: interrupted while waiting to retry.";
                    }
                    delayMs *= 2;
                    continue;
                }
                return "API Error: " + e.getStatusCode() + e.getResponseBodyAsString();

            } catch (RestClientException e) {
                return "API Error: " + e.getMessage();
            }
        }
        return "API Error: unknown failure";
    }

    private HttpHeaders buildHeaders() {
        HttpHeaders h = new HttpHeaders();
        h.setBearerAuth(apiKey);
        h.setContentType(MediaType.APPLICATION_JSON);
        h.set("HTTP-Referer", "http://localhost:8080");
        h.set("X-Title",      "SE331 Chatbot");
        return h;
    }

    private String parseReply(JsonNode body) {
        if (body == null) return "Error: empty response from API.";
        JsonNode content = body.path("choices").path(0)
                               .path("message").path("content");
        return content.isMissingNode()
                ? "Error: unexpected API response" + body
                : content.asText();
    }
}
```


#### Short summary: 

empty definition using pc, found symbol in pc: org/springframework/web/client/HttpStatusCodeException#