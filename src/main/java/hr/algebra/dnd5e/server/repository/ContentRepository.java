package hr.algebra.dnd5e.server.repository;

import hr.algebra.dnd5e.server.model.Content;
import hr.algebra.dnd5e.server.model.ContentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ContentRepository extends JpaRepository <Content, Integer> {
    @Query("select c from Content c where c.contentType.name = :type and c.account is null or c.account.id = :accountId")
    List<Content> findVisible(String type, Integer accountId);

    @Query("select c.contentKey from Content c where c.sourceKey = :source")
    Set<String> findKeysBySource(String source);

    Optional<Content>findByAccountIdAndSourceKeyAndContentKey(Integer accountId, String sourceKey, String contentKey);

}
