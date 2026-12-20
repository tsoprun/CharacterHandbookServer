package hr.algebra.dnd5e.server.dto.campaign.character;

import jakarta.validation.constraints.NotBlank;

import java.text.StringCharacterIterator;

public record CampaignCharacterPublishRequest(@NotBlank String characterKey) {
}
