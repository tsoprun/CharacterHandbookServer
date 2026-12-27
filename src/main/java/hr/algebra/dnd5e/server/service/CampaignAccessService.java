package hr.algebra.dnd5e.server.service;

import hr.algebra.dnd5e.server.model.Campaign;
import hr.algebra.dnd5e.server.repository.CampaignMemberRepository;
import hr.algebra.dnd5e.server.repository.CampaignRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CampaignAccessService {

    private final CampaignRepository campaignRepository;
    private final CampaignMemberRepository campaignMemberRepository;

    public Campaign findWithAccess(Integer campaignId, Integer accountId) {
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Campaign not found"));

        if (!isGameMaster(campaign, accountId)
                && !campaignMemberRepository.existsByCampaignIdAndAccountId(campaignId, accountId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Campaign not found");
        }
        return campaign;
    }


    public boolean isGameMaster(Campaign campaign, Integer accountId) {
        return campaign.getGameMaster().getId().equals(accountId);
    }


}