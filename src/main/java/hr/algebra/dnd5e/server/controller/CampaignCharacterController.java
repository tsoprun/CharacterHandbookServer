package hr.algebra.dnd5e.server.controller;


import hr.algebra.dnd5e.server.dto.campaign.character.CampaignCharacterPublishRequest;
import hr.algebra.dnd5e.server.dto.campaign.character.CampaignCharacterResponse;
import hr.algebra.dnd5e.server.service.CampaignCharacterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/campaigns/{campaignId}")
@RequiredArgsConstructor
public class CampaignCharacterController {
    private final CampaignCharacterService campaignCharacterService;

    @GetMapping("/characters")
    public List<CampaignCharacterResponse> getAll(@AuthenticationPrincipal Integer accoundId,
                                                  @PathVariable Integer campaignId){
        return campaignCharacterService.getAll(accoundId, campaignId);
    }

    @PutMapping("/character")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void publish(@AuthenticationPrincipal Integer accountId,
                        @PathVariable Integer campaignId,
                        @Valid @RequestBody CampaignCharacterPublishRequest request){
        campaignCharacterService.publish(accountId, campaignId, request);
    }

    @DeleteMapping("/character")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@AuthenticationPrincipal Integer accountId,
                       @PathVariable Integer campaignId){
        campaignCharacterService.remove(accountId, campaignId);
    }

}
