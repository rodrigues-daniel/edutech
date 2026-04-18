// MemoryPalace.java
package br.com.edutech.domain;

import java.time.Instant;
import java.util.List;

public record MemoryPalace(
    Long id,
    String userId,
    String name,
    String description,
    Instant createdAt,
    List<Room> rooms
) {
    public record Room(
        Long id,
        String name,
        int position,
        List<Item> items
    ) {}

    public record Item(
        Long id,
        String keyword,
        String association,
        String mnemonic,
        String imageUrl,
        int position
    ) {}
}