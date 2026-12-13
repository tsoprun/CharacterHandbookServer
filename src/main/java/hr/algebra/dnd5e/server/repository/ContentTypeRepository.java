package hr.algebra.dnd5e.server.repository;

import hr.algebra.dnd5e.server.model.ContentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContentTypeRepository extends JpaRepository<ContentType, Integer> {
    Optional<ContentType> findByName(String name);
}
