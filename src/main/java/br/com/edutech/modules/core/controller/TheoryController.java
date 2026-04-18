// TheoryController.java
package br.com.edutech.modules.core.controller;

import br.com.edutech.modules.core.service.TheoryService;
import br.com.edutech.domain.TheoryContent;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/theory")
public class TheoryController {

    private final TheoryService theoryService;

    public TheoryController(TheoryService theoryService) {
        this.theoryService = theoryService;
    }

    @GetMapping
    public ResponseEntity<List<TheoryContent>> listAll(
            @RequestParam(required = false) String subject,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(defaultValue = "0")  int offset) {
        return ResponseEntity.ok(theoryService.findAll(subject, limit, offset));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TheoryContent> findById(@PathVariable Long id) {
        return theoryService.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<TheoryContent> create(@RequestBody TheoryContent content) {
        return ResponseEntity.ok(theoryService.save(content));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TheoryContent> update(
            @PathVariable Long id,
            @RequestBody TheoryContent content) {
        return ResponseEntity.ok(theoryService.update(id, content));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        theoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}