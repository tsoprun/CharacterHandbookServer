package hr.algebra.dnd5e.server.repository;

import hr.algebra.dnd5e.server.model.CampaignContentMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CampaignContentMemberRepository extends JpaRepository<CampaignContentMember, Integer> {
    List<CampaignContentMember>findByCampaignContentId(Integer campaignContentId);

    boolean existsByCampaignContentIdAndAccountId(Integer campaignContentId, Integer accountId);

    @Modifying
    @Query("""
        delete from CampaignContentMember m
        where m.campaignContent.id in (select cc.id from CampaignContent cc where cc.content.id = :contentId)
        """)
    void deleteByContentId(Integer contentId);
}
