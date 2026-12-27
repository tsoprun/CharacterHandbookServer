package hr.algebra.dnd5e.server.repository;

import hr.algebra.dnd5e.server.model.GameCharacter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CharacterRepository extends JpaRepository<GameCharacter,Integer> {
    List<GameCharacter>findByAccountId(Integer accountId);
    Optional<GameCharacter> findByAccountIdAndCharacterKey(Integer accountId, String characterKey);

}
