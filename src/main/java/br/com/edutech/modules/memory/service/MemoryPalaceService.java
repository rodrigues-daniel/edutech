// MemoryPalaceService.java
package br.com.edutech.modules.memory.service;

import br.com.edutech.domain.MemoryPalace;
import br.com.edutech.modules.memory.repository.MemoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MemoryPalaceService {

    private final MemoryRepository memoryRepository;

    public MemoryPalaceService(MemoryRepository memoryRepository) {
        this.memoryRepository = memoryRepository;
    }

    public List<MemoryPalace> findByUser(String userId) {
        return memoryRepository.findByUser(userId);
    }

    public Optional<MemoryPalace> findById(Long id) {
        return memoryRepository.findById(id);
    }

    public MemoryPalace save(MemoryPalace palace) {
        Long id = memoryRepository.savePalace(palace);
        for (var room : palace.rooms()) {
            Long roomId = memoryRepository.saveRoom(id, room);
            for (var item : room.items()) {
                memoryRepository.saveItem(roomId, item);
            }
        }
        return memoryRepository.findById(id).orElseThrow();
    }

    public void delete(Long id) {
        memoryRepository.deletePalace(id);
    }

    public void addItem(Long roomId, MemoryPalace.Item item) {
        memoryRepository.saveItem(roomId, item);
    }
}