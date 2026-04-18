// AgentController.java
package br.com.edutech.modules.agent.controller;

import br.com.edutech.modules.agent.AgentOrchestrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/agents")
public class AgentController {

    private final AgentOrchestrationService orchestration;

    public AgentController(AgentOrchestrationService orchestration) {
        this.orchestration = orchestration;
    }

    @PostMapping("/query")
    public ResponseEntity<Map<String, String>> query(@RequestBody Map<String, String> body) {
        String result = orchestration.route(body.get("userId"), body.get("input"));
        return ResponseEntity.ok(Map.of("result", result));
    }

    @GetMapping("/study-plan")
    public ResponseEntity<Map<String, String>> studyPlan(
            @RequestParam String userId,
            @RequestParam String examDate,
            @RequestParam String examFocus) {
        String plan = orchestration.studyPlan(userId, examDate, examFocus);
        return ResponseEntity.ok(Map.of("plan", plan));
    }

    @GetMapping("/evaluate")
    public ResponseEntity<Map<String, String>> evaluate(@RequestParam String userId) {
        String evaluation = orchestration.evaluate(userId);
        return ResponseEntity.ok(Map.of("evaluation", evaluation));
    }

    @PostMapping("/content")
    public ResponseEntity<Map<String, String>> generate(@RequestBody Map<String, String> body) {
        String content = orchestration.generateContent(body.get("input"));
        return ResponseEntity.ok(Map.of("result", content));
    }
}