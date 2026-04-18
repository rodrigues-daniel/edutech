// MemoryController.java
package br.com.edutech.modules.memory.controller;

import br.com.edutech.domain.MemoryPalace;
import br.com.edutech.modules.memory.service.MemoryPalaceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/memory")
public class MemoryController {

    private final MemoryPalaceService memoryPalaceService;

    public MemoryController(MemoryPalaceService memoryPalaceService) {
        this.memoryPalaceService = memoryPalaceService;
    }

    @GetMapping("/palaces")
    public ResponseEntity<List<MemoryPalace>> listPalaces(@RequestParam String userId) {
        return ResponseEntity.ok(memoryPalaceService.findByUser(userId));
    }

    @GetMapping("/palaces/{id}")
    public ResponseEntity<MemoryPalace> findById(@PathVariable Long id) {
        return memoryPalaceService.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/palaces")
    public ResponseEntity<MemoryPalace> create(@RequestBody MemoryPalace palace) {
        return ResponseEntity.ok(memoryPalaceService.save(palace));
    }

    @DeleteMapping("/palaces/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        memoryPalaceService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/palaces/{palaceId}/rooms/{roomId}/items")
    public ResponseEntity<Void> addItem(
            @PathVariable Long palaceId,
            @PathVariable Long roomId,
            @RequestBody MemoryPalace.Item item) {
        memoryPalaceService.addItem(roomId, item);
        return ResponseEntity.noContent().build();
    }
}