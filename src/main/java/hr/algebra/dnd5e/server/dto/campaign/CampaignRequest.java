package hr.algebra.dnd5e.server.dto.campaign;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CampaignRequest(@NotBlank @Size(max=100) String name) {
}
