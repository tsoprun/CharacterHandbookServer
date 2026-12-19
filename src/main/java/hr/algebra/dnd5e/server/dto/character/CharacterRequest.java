package hr.algebra.dnd5e.server.dto.character;

import jakarta.validation.constraints.*;
import tools.jackson.databind.JsonNode;

public record CharacterRequest(
        @NotBlank @Size(max=100) String name,
        @Size(max=100) String race,
        @Size(max=100) String characterClass,
        @NotNull @Min(1) @Max(20) Integer level,
        @NotNull JsonNode data
) { }
