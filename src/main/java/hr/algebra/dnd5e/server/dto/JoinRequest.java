package hr.algebra.dnd5e.server.dto;

import jakarta.validation.constraints.NotBlank;

public record JoinRequest(@NotBlank String code) {
}
