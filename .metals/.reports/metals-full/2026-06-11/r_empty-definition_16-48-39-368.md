error id: file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/controller/ChatController.java:_empty_/ChatMessage#
file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/controller/ChatController.java
empty definition using pc, found symbol in pc: _empty_/ChatMessage#
empty definition using semanticdb
empty definition using fallback
non-local guesses:

offset: 2285
uri: file://<HOME>/Library/CloudStorage/OneDrive-DePaulUniversity/SE%20333%20(DJ%20Kim)/llm-enabled-se/llm-enabled-se/src/main/java/edu/depaul/se331/chatbot/controller/ChatController.java
text:
```scala
package edu.depaul.se331.chatbot.controller;

import edu.depaul.se331.chatbot.model.ChatMessage;
import edu.depaul.se331.chatbot.model.ChatRequest;
import edu.depaul.se331.chatbot.model.ChatResponse;
import edu.depaul.se331.chatbot.model.SummarizeRequest;
import edu.depaul.se331.chatbot.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * ChatController — HTTP layer for the chatbot.
 *
 * Endpoints:
 *   POST   /api/chat                       send a message, get a reply
 *   DELETE /api/chat/history               clear "default" session history
 *   DELETE /api/chat/history/{sessionId}   clear a specific session  (Ex 3)
 *   GET    /api/chat/history               inspect "default" history
 *   GET    /api/chat/history/{sessionId}   inspect a specific session (Ex 3)
 *   POST   /api/chat/summarize             one-shot TL;DR             (Ex 2)
 */
@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    // ── Chat ───────────────────────────────────────────────────

    /**
     * Send a message to the chatbot.
     *
     * Request body : { "message": "...", "sessionId": "optional" }
     * Response body: { "reply": "..." }
     */
    @PostMapping
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest req) {
        if (req.getMessage() == null || req.getMessage().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(new ChatResponse("Please provide a non-empty message."));
        }
        String reply = chatService.chat(req.getMessage().trim(), req.getSessionId());
        return ResponseEntity.ok(new ChatResponse(reply));
    }

    // ── History (default session) ──────────────────────────────

    @DeleteMapping("/history")
    public ResponseEntity<Map<String, String>> clearHistory() {
        chatService.resetHistory(null);
        return ResponseEntity.ok(Map.of("status", "History cleared for default session."));
    }

    @GetMapping("/history")
    public ResponseEntity<List<Cha@@tMessage>> getHistory() {
        return ResponseEntity.ok(chatService.getHistory(null));
    }

    // ── History (named session — Exercise 3) ───────────────────

    @DeleteMapping("/history/{sessionId}")
    public ResponseEntity<Map<String, String>> clearSessionHistory(
            @PathVariable String sessionId) {
        chatService.resetHistory(sessionId);
        return ResponseEntity.ok(
            Map.of("status", "History cleared for session: " + sessionId));
    }

    @GetMapping("/history/{sessionId}")
    public ResponseEntity<List<ChatMessage>> getSessionHistory(
            @PathVariable String sessionId) {
        return ResponseEntity.ok(chatService.getHistory(sessionId));
    }

    // ── Summarize (Exercise 2) ─────────────────────────────────

    @PostMapping("/summarize")
    public ResponseEntity<ChatResponse> summarize(@RequestBody SummarizeRequest req) {
        if (req.getText() == null || req.getText().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(new ChatResponse("Please provide text to summarize."));
        }
        return ResponseEntity.ok(new ChatResponse(chatService.summarize(req.getText().trim())));
    }
}
```


#### Short summary: 

empty definition using pc, found symbol in pc: _empty_/ChatMessage#