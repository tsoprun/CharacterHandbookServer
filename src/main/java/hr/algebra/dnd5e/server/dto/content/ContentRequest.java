package hr.algebra.dnd5e.server.dto.content;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tools.jackson.databind.JsonNode;

public record ContentRequest(
        @NotBlank String type,
        @NotBlank @Size(max=100) String name,
        @NotNull JsonNode data
        ) {
}
