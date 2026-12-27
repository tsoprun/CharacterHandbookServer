package hr.algebra.dnd5e.server.repository;

import hr.algebra.dnd5e.server.model.CampaignMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CampaignMemberRepository extends JpaRepository<CampaignMember, Integer> {
    List<CampaignMember> findByCampaignId(Integer campaignId);
    Optional<CampaignMember> findByCampaignIdAndAccountId(Integer campaignId, Integer accountId);
    boolean existsByCampaignIdAndAccountId(Integer campaignId, Integer accountId);




}
