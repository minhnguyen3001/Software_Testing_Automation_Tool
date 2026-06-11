package edu.depaul.se331.chatbot.model;

import jakarta.persistence.*;


@Entity
@Table(name = "chat_messages")
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Long id;

   
    @Column(nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private String sessionId = "default";

    @Column(nullable = false)
    private String role;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    public ChatMessage() {}

    public ChatMessage(String role, String content) {
        this.role    = role;
        this.content = content;
    }

    public ChatMessage(String sessionId, String role, String content) {
        this.sessionId = sessionId;
        this.role      = role;
        this.content   = content;
    }

    public Long   getId()        { return id; }
    public void   setId(Long id) { this.id = id; }

    public String getSessionId()                { return sessionId; }
    public void   setSessionId(String s)        { this.sessionId = s; }

    public String getRole()                     { return role; }
    public void   setRole(String role)          { this.role = role; }

    public String getContent()                  { return content; }
    public void   setContent(String content)    { this.content = content; }

    @Override
    public String toString() {
        return "ChatMessage{sessionId='" + sessionId
             + "', role='" + role + "', content='" + content + "'}";
    }
}