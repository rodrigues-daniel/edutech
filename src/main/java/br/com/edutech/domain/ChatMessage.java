// domain/ChatMessage.java  ← renomeado de AiMessage.java
package br.com.edutech.domain;

import java.time.Instant;

public record ChatMessage(      // era AiMessage — evita conflito com langchain4j
    Long id,
    String sessionId,
    String role,
    String content,
    Instant createdAt
) {}