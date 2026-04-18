// AiController.java
package br.com.edutech.modules.ai.controller;

import br.com.edutech.modules.ai.service.ChatService;
import br.com.edutech.modules.ai.service.ContentGenerationService;
import br.com.edutech.modules.ai.service.RagService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final ChatService chatService;
    private final RagService ragService;
    private final ContentGenerationService contentService;

    public AiController(ChatService chatService,
                        RagService ragService,
                        ContentGenerationService contentService) {
        this.chatService    = chatService;
        this.ragService     = ragService;
        this.contentService = contentService;
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, String> body) {
        String reply = chatService.chat(body.get("sessionId"), body.get("message"));
        return ResponseEntity.ok(Map.of("reply", reply));
    }

    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamChat(
            @RequestParam String sessionId,
            @RequestParam String message) {
        return chatService.streamChat(sessionId, message);
    }

    @PostMapping("/rag")
    public ResponseEntity<Map<String, String>> rag(@RequestBody Map<String, String> body) {
        String answer = ragService.query(body.get("question"));
        return ResponseEntity.ok(Map.of("answer", answer));
    }

    @PostMapping("/generate/flashcard")
    public ResponseEntity<Map<String, String>> flashcard(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(Map.of("result", contentService.generateFlashcard(body.get("topic"))));
    }

    @PostMapping("/generate/mnemonic")
    public ResponseEntity<Map<String, String>> mnemonic(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(Map.of("result", contentService.generateMnemonic(body.get("content"))));
    }

    @PostMapping("/generate/question")
    public ResponseEntity<Map<String, String>> question(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(Map.of("result",
            contentService.generateQuestion(body.get("subject"), body.get("topic"), body.get("difficulty"))));
    }

    @PostMapping("/generate/summary")
    public ResponseEntity<Map<String, String>> summary(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(Map.of("result", contentService.generateSummary(body.get("content"))));
    }
}