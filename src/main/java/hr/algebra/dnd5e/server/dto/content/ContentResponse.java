package hr.algebra.dnd5e.server.dto.content;

import com.fasterxml.jackson.annotation.JsonRawValue;

public record ContentResponse(
        String key,
        String source,
        String type,
        String name,
        @JsonRawValue String data,
        String imageName
) {
}
