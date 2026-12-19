package hr.algebra.dnd5e.server.dto.character;

import java.time.LocalDateTime;

public record CharacterSummary(
        String key,
        String name,
        String race,
        String characterClass,
        Integer level,
        String imageName,
        String activeDevice,
        LocalDateTime updatedAt
) {
}
