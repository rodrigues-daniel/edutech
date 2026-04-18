// PomodoroController.java
package br.com.edutech.modules.core.controller;

import br.com.edutech.modules.core.service.PomodoroService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/pomodoro")
public class PomodoroController {

    private final PomodoroService pomodoroService;

    public PomodoroController(PomodoroService pomodoroService) {
        this.pomodoroService = pomodoroService;
    }

    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> start(
            @RequestParam String userId,
            @RequestParam(required = false) String subject,
            @RequestParam(defaultValue = "25") int durationMin) {
        Long sessionId = pomodoroService.start(userId, subject, durationMin);
        return ResponseEntity.ok(Map.of("sessionId", sessionId, "durationMin", durationMin));
    }

    @PostMapping("/{sessionId}/finish")
    public ResponseEntity<Void> finish(@PathVariable Long sessionId) {
        pomodoroService.finish(sessionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/history")
    public ResponseEntity<?> history(
            @RequestParam String userId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(pomodoroService.history(userId, limit));
    }
}