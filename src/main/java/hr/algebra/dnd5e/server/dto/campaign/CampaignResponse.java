package hr.algebra.dnd5e.server.dto.campaign;

import java.util.List;

public record CampaignResponse(
        Integer id,
        String name,
        String joinCode,
        String gameMaster,
        boolean isGameMaster,
        List<MemberResponse>members
) {
}
