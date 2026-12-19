package hr.algebra.dnd5e.server.repository;

import hr.algebra.dnd5e.server.model.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CampaignRepository extends JpaRepository<Campaign, Integer> {
    Optional<Campaign> findByJoinCode(String joinCode);

    boolean existsByJoinCode(String joinCode);

    @Query("""
               select c from Campaign c
               where c.gameMaster.id = :accountId
                  or exists (select m from CampaignMember m 
                            where m.campaign=c and m.account.id = :accountId)
          """)
    List<Campaign> findAllForAccount(Integer accountId);
}
