package hr.algebra.dnd5e.server.dto.character;

import hr.algebra.dnd5e.server.model.CharacterHidden;
import hr.algebra.dnd5e.server.model.GameCharacter;
import hr.algebra.dnd5e.server.repository.CharacterHiddenRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record HiddenRequest(@NotNull List<@NotBlank @Size(max=50) String>properties) {
}
