// MemoryRepository.java
package br.com.edutech.modules.memory.repository;

import br.com.edutech.domain.MemoryPalace;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MemoryRepository {

    private final JdbcClient jdbc;

    public MemoryRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<MemoryPalace> findByUser(String userId) {
        return jdbc.sql("""
                SELECT id, user_id, name, description, created_at
                FROM memory_palace WHERE user_id = :userId
                ORDER BY created_at DESC
                """)
            .param("userId", userId)
            .query((rs, row) -> new MemoryPalace(
                rs.getLong("id"), rs.getString("user_id"),
                rs.getString("name"), rs.getString("description"),
                rs.getTimestamp("created_at").toInstant(), List.of()
            ))
            .list();
    }

    public Optional<MemoryPalace> findById(Long id) {
        return jdbc.sql("""
                SELECT id, user_id, name, description, created_at
                FROM memory_palace WHERE id = :id
                """)
            .param("id", id)
            .query((rs, row) -> {
                List<MemoryPalace.Room> rooms = loadRooms(rs.getLong("id"));
                return new MemoryPalace(
                    rs.getLong("id"), rs.getString("user_id"),
                    rs.getString("name"), rs.getString("description"),
                    rs.getTimestamp("created_at").toInstant(), rooms
                );
            })
            .optional();
    }

    private List<MemoryPalace.Room> loadRooms(Long palaceId) {
        return jdbc.sql("""
                SELECT id, name, position FROM memory_room
                WHERE palace_id = :palaceId ORDER BY position
                """)
            .param("palaceId", palaceId)
            .query((rs, row) -> new MemoryPalace.Room(
                rs.getLong("id"), rs.getString("name"),
                rs.getInt("position"), loadItems(rs.getLong("id"))
            ))
            .list();
    }

    private List<MemoryPalace.Item> loadItems(Long roomId) {
        return jdbc.sql("""
                SELECT id, keyword, association, mnemonic, image_url, position
                FROM memory_item WHERE room_id = :roomId ORDER BY position
                """)
            .param("roomId", roomId)
            .query((rs, row) -> new MemoryPalace.Item(
                rs.getLong("id"), rs.getString("keyword"),
                rs.getString("association"), rs.getString("mnemonic"),
                rs.getString("image_url"), rs.getInt("position")
            ))
            .list();
    }

    public Long savePalace(MemoryPalace p) {
        return jdbc.sql("""
                INSERT INTO memory_palace (user_id, name, description, created_at)
                VALUES (:userId, :name, :description, NOW()) RETURNING id
                """)
            .param("userId", p.userId()).param("name", p.name())
            .param("description", p.description())
            .query(Long.class).single();
    }

    public Long saveRoom(Long palaceId, MemoryPalace.Room r) {
        return jdbc.sql("""
                INSERT INTO memory_room (palace_id, name, position)
                VALUES (:palaceId, :name, :position) RETURNING id
                """)
            .param("palaceId", palaceId).param("name", r.name())
            .param("position", r.position())
            .query(Long.class).single();
    }

    public void saveItem(Long roomId, MemoryPalace.Item i) {
        jdbc.sql("""
                INSERT INTO memory_item (room_id, keyword, association, mnemonic, image_url, position)
                VALUES (:roomId, :keyword, :association, :mnemonic, :imageUrl, :position)
                """)
            .param("roomId", roomId).param("keyword", i.keyword())
            .param("association", i.association()).param("mnemonic", i.mnemonic())
            .param("imageUrl", i.imageUrl()).param("position", i.position())
            .update();
    }

    public void deletePalace(Long id) {
        jdbc.sql("DELETE FROM memory_palace WHERE id = :id").param("id", id).update();
    }
}