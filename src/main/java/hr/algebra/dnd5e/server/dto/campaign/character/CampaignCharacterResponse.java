package hr.algebra.dnd5e.server.dto.campaign.character;

import com.fasterxml.jackson.annotation.JsonRawValue;

import java.time.LocalDateTime;
import java.util.List;

public record CampaignCharacterResponse(
        Integer accountId,
        String username,
        String key,
        String name,
        String race,
        String characterClass,
        Integer level,
        @JsonRawValue String data,
        String imageName,
        List<String> hidden,
        LocalDateTime updatedAt
) {
}
