// SimuladoController.java
package br.com.edutech.modules.question.controller;

import br.com.edutech.domain.Simulado;
import br.com.edutech.domain.SimuladoResult;
import br.com.edutech.modules.question.service.SimuladoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/simulados")
public class SimuladoController {

    private final SimuladoService simuladoService;

    public SimuladoController(SimuladoService simuladoService) {
        this.simuladoService = simuladoService;
    }

    @PostMapping
    public ResponseEntity<Simulado> create(@RequestBody Map<String, Object> body) {
        String userId  = (String) body.get("userId");
        String title   = (String) body.get("title");
        String subject = (String) body.get("subject");
        int    total   = (int)    body.getOrDefault("totalQuestions", 10);
        return ResponseEntity.ok(simuladoService.create(userId, title, subject, total));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Simulado> findById(@PathVariable Long id) {
        return simuladoService.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Simulado>> listByUser(@RequestParam String userId) {
        return ResponseEntity.ok(simuladoService.findByUser(userId));
    }

    @PostMapping("/{id}/answer")
    public ResponseEntity<Void> answer(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        simuladoService.answer(id,
            Long.parseLong(body.get("questionId")),
            body.get("letter"));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/finish")
    public ResponseEntity<SimuladoResult> finish(@PathVariable Long id) {
        return ResponseEntity.ok(simuladoService.finish(id));
    }
}