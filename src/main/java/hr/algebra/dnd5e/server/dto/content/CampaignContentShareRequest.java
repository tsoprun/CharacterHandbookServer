package hr.algebra.dnd5e.server.dto.content;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record CampaignContentShareRequest(
        @NotBlank String source,
        @NotBlank String key,
        boolean sharedWithAll,
        List<Integer> memberIds
) {
}
