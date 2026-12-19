package hr.algebra.dnd5e.server.dto.campaign;

import jakarta.validation.constraints.NotBlank;

public record CampaignJoinRequest(@NotBlank String code) {
}
