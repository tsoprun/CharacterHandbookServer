package hr.algebra.dnd5e.server.repository;

import hr.algebra.dnd5e.server.model.CharacterHidden;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CharacterHiddenRepository extends JpaRepository<CharacterHidden, Integer> {
    List<CharacterHidden> findByCharacterId(Integer characterId);

    @Modifying
    @Query("delete from CharacterHidden ch where ch.character.id = :characterId")
    void deleteByCharacterId(Integer characterId);
}
