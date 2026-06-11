error id: file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/service/ChatService.java
file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/service/ChatService.java
### com.thoughtworks.qdox.parser.ParseException: syntax error @[240,1]

error in qdox parser
file content:
```java
offset: 7892
uri: file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/service/ChatService.java
text:
```scala
package edu.depaul.se331.chatbot.service;

import com.fasterxml.jackson.databind.JsonNode;
import edu.depaul.se331.chatbot.model.ChatMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ChatService — the core of the chatbot.
 *
 * Responsibilities:
 *   1. Maintain the in-memory conversation history.
 *   2. Build a request payload in OpenAI-compatible format.
 *   3. Call the OpenRouter API and return the assistant's reply.
 *
 * ──────────────────────────────────────────────────────────────
 * EXTENSION POINTS (clearly marked with "// EXTEND:" comments)
 * ──────────────────────────────────────────────────────────────
 */
@Service
public class ChatService {

    // ── Configuration ─────────────────────────────────────────
    // Values are read from src/main/resources/application.properties

    @Value("${openrouter.api.key}")
    private String apiKey;

    @Value("${openrouter.api.url}")
    private String apiUrl;

    /** Model to use.  Change in application.properties. */
    @Value("${openrouter.model}")
    private String model;

    /**
     * The system prompt defines your chatbot's persona and rules.
     *
     * EXTEND: Change this in application.properties to create a
     * specialized assistant (tutor, code reviewer, chef, etc.).
     */
    @Value("${chatbot.system.prompt}")
    private String systemPrompt;

    // ── State ─────────────────────────────────────────────────
    private final RestTemplate restTemplate;

    /**
     * In-memory conversation history shared by all users.
     *
     * NOTE: Because this is a singleton Spring bean, all browser
     * sessions see the same history. This is intentional for
     * simplicity in a student demo.
     *
     * EXTEND: Replace this list with a Map<String, List<ChatMessage>>
     * keyed by session ID to support multiple independent users.
     */
    private final List<ChatMessage> history = new ArrayList<>();

    public ChatService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // ── Public API ────────────────────────────────────────────

    /**
     * Send a user message to the LLM and return the assistant reply.
     *
     * High-level flow:
     *   user message → append to history
     *   → build payload (system + history) → POST to OpenRouter
     *   → parse reply → append to history → return reply
     */
    public String chat(String userMessage) {
        history.add(new ChatMessage("user", userMessage));

        String reply = callOpenRouter();

        history.add(new ChatMessage("assistant", reply));
        return reply;
    }

    /** Clear history so the next message starts a fresh conversation. */
    public void resetHistory() {
        history.clear();
    }

    /** Read-only view of history (useful for debugging or future features). */
    public List<ChatMessage> getHistory() {
        return List.copyOf(history);
    }

    // ── Private helpers ───────────────────────────────────────

    /**
     * Build the request body and call OpenRouter.
     *
     * OpenRouter uses the same JSON format as the OpenAI Chat API:
     * {
     *   "model": "...",
     *   "messages": [
     *     { "role": "system",    "content": "..." },
     *     { "role": "user",      "content": "..." },
     *     { "role": "assistant", "content": "..." },
     *     ...
     *   ]
     * }
     */
    private String callOpenRouter() {
        // Build the messages list: system prompt first, then full history
        private String callOpenRouter(List<ChatMessage> messages) {

        // Build request body as a plain Map — Jackson serializes it to JSON
        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("messages", messages);

        // EXTEND: Add optional parameters here, for example:
        //   body.put("temperature", 0.7);   // 0 = deterministic, 1 = creative
        //   body.put("max_tokens", 512);

        HttpHeaders headers = buildHeaders();
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        // Retry loop for transient rate-limit (429) errors.
        final int maxAttempts = 4;
        long delayMs = 1000L; // initial backoff

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                ResponseEntity<JsonNode> response =
                        restTemplate.postForEntity(apiUrl, request, JsonNode.class);

                return parseReply(response.getBody());

            } catch (HttpStatusCodeException e) {
                // If rate-limited, retry with exponential backoff
                if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                    if (attempt == maxAttempts) {
                        return "API Error: 429 Too Many Requests - " + e.getResponseBodyAsString();
                    }
                    try {
                        Thread.sleep(delayMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return "API Error: interrupted while waiting to retry.";
                    }
                    delayMs *= 2;
                    continue;
                }

                // Non-retriable HTTP error — return body for debugging
                String respBody = e.getResponseBodyAsString();
                return "API Error: " + e.getStatusCode() + " - " + respBody;

            } catch (RestClientException e) {
                // Network / client error — do not retry by default
                return "API Error: " + e.getMessage();
            }
        }

        return "API Error: unknown failure";
    }

    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);
        // OpenRouter asks for these headers to identify your app
        headers.set("HTTP-Referer", "http://localhost:8080");
        headers.set("X-Title", "SE331 Chatbot");
        return headers;
    }

    
    /**
     * Extract the assistant's text from the OpenRouter response.
     *
     * Response shape (same as OpenAI):
     * {
     *   "choices": [
     *     { "message": { "role": "assistant", "content": "Hello!" } }
     *   ]
     * }
     */
    private String parseReply(JsonNode responseBody) {
        if (responseBody == null) {
            return "Error: empty response from API.";
        }
        JsonNode content = responseBody
                .path("choices")
                .path(0)
                .path("message")
                .path("content");

        if (content.isMissingNode()) {
            // Surface the raw response so students can debug
            return "Error: unexpected API response — " + responseBody;
        }
        return content.asText();
    }


    //  method that sends a one-shot message (no history) to the LLM asking for a TL;DR.

    public String summarize(String text) {
    String prompt = """
            Please provide a concise TL;DR summary of the following text.

            Text:
            %s
            """.formatted(text);


    List<ChatMessage> messages = new ArrayList<>();

    messages.add(new ChatMessage(
            "system",
            "You are a helpful summarization assistant. Return a concise TL;DR."
    ));

    messages.add(new ChatMessage(
            "user",
            prompt
    ));

    return callOpenRouter(messages);
}

}
@@
```

```



#### Error stacktrace:

```
com.thoughtworks.qdox.parser.impl.Parser.yyerror(Parser.java:2025)
	com.thoughtworks.qdox.parser.impl.Parser.yyparse(Parser.java:2147)
	com.thoughtworks.qdox.parser.impl.Parser.parse(Parser.java:2006)
	com.thoughtworks.qdox.library.SourceLibrary.parse(SourceLibrary.java:232)
	com.thoughtworks.qdox.library.SourceLibrary.parse(SourceLibrary.java:190)
	com.thoughtworks.qdox.library.SourceLibrary.addSource(SourceLibrary.java:94)
	com.thoughtworks.qdox.library.SourceLibrary.addSource(SourceLibrary.java:89)
	com.thoughtworks.qdox.library.SortedClassLibraryBuilder.addSource(SortedClassLibraryBuilder.java:162)
	com.thoughtworks.qdox.JavaProjectBuilder.addSource(JavaProjectBuilder.java:174)
	scala.meta.internal.mtags.JavaMtags.indexRoot(JavaMtags.scala:49)
	scala.meta.internal.metals.SemanticdbDefinition$.foreachWithReturnMtags(SemanticdbDefinition.scala:99)
	scala.meta.internal.metals.Indexer.indexSourceFile(Indexer.scala:560)
	scala.meta.internal.metals.Indexer.$anonfun$reindexWorkspaceSources$3(Indexer.scala:691)
	scala.meta.internal.metals.Indexer.$anonfun$reindexWorkspaceSources$3$adapted(Indexer.scala:688)
	scala.collection.IterableOnceOps.foreach(IterableOnce.scala:630)
	scala.collection.IterableOnceOps.foreach$(IterableOnce.scala:628)
	scala.collection.AbstractIterator.foreach(Iterator.scala:1313)
	scala.meta.internal.metals.Indexer.reindexWorkspaceSources(Indexer.scala:688)
	scala.meta.internal.metals.MetalsLspService.$anonfun$onChange$2(MetalsLspService.scala:940)
	scala.runtime.java8.JFunction0$mcV$sp.apply(JFunction0$mcV$sp.scala:18)
	scala.concurrent.Future$.$anonfun$apply$1(Future.scala:691)
	scala.concurrent.impl.Promise$Transformation.run(Promise.scala:500)
	java.base/java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1095)
	java.base/java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:619)
	java.base/java.lang.Thread.run(Thread.java:1447)
```
#### Short summary: 

QDox parse error in file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/service/ChatService.java