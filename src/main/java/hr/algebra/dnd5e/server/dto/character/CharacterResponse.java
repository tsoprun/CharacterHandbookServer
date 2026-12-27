package hr.algebra.dnd5e.server.dto.character;

import com.fasterxml.jackson.annotation.JsonRawValue;

import java.time.LocalDateTime;

public record CharacterResponse(
        String key,
        String name,
        String race,
        String characterClass,
        Integer level,
        @JsonRawValue String data,
        String imageName,
        String activeDevice,
        LocalDateTime updatedAt
) {
}
