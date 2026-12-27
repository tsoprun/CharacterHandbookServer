package hr.algebra.dnd5e.server.repository;

import hr.algebra.dnd5e.server.model.CampaignContent;
import hr.algebra.dnd5e.server.model.CampaignContentMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CampaignContentRepository extends JpaRepository<CampaignContent, Integer> {
    List<CampaignContent>findByCampaignId(Integer campaignId);

    Optional<CampaignContent>findByCampaignIdAndContentId(Integer campaignId, Integer contentId);

    boolean existsByContentId(Integer contentId);

    @Query("""
            select cc from CampaignContent cc
            where cc.campaign.id= :campaignId
            and (cc.sharedBy.id = :accountId
             or cc.sharedWithAll=true
             or exists (select m from CampaignContentMember m 
             where m.campaignContent=cc and m.account.id= :accountId))
           """)
    List<CampaignContent>findVisible(Integer campaignId, Integer accountId);

    @Modifying
    @Query("delete from CampaignContent cc where cc.content.id = :contentId")
    void deleteByContentId(Integer contentId);

    List<CampaignContent> findByContentId(Integer contentId);
}
