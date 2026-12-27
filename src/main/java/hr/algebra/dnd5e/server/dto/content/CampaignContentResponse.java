package hr.algebra.dnd5e.server.dto.content;

import java.time.LocalDateTime;
import java.util.List;

public record CampaignContentResponse(
        Integer id,
        ContentResponse content,
        Integer sharedById,
        String sharedBy,
        boolean sharedWithAll,
        List<Integer> memberIds,
        LocalDateTime sharedAt
) {
}
