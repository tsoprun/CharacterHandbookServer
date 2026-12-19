package hr.algebra.dnd5e.server.controller;


import hr.algebra.dnd5e.server.dto.campaign.CampaignRequest;
import hr.algebra.dnd5e.server.dto.campaign.CampaignResponse;
import hr.algebra.dnd5e.server.dto.campaign.CampaignSummary;
import hr.algebra.dnd5e.server.dto.campaign.CampaignJoinRequest;
import hr.algebra.dnd5e.server.service.CampaignService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/campaigns")
@RequiredArgsConstructor

public class CampaignController {
    public final CampaignService campaignService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CampaignResponse create(@AuthenticationPrincipal Integer accountId,
                                   @Valid @RequestBody CampaignRequest request){
        return campaignService.create(accountId, request);
    }

    @PostMapping("/join")
    public CampaignResponse join(@AuthenticationPrincipal Integer accountId,
                                 @Valid @RequestBody CampaignJoinRequest request) {
        return campaignService.join(accountId, request);
    }

    @GetMapping
    public List<CampaignSummary>getAll(@AuthenticationPrincipal Integer accountId){
        return campaignService.getAll(accountId);
    }

    @GetMapping("(/{id}")
    public CampaignResponse get(@AuthenticationPrincipal Integer accountId,
                                @PathVariable Integer id){
        return campaignService.get(accountId, id);
    }

    @DeleteMapping("/{id}/members/{memberId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(@AuthenticationPrincipal Integer accountId,
                             @PathVariable Integer id,
                             @PathVariable Integer memberId){
        campaignService.removeMember(accountId, id, memberId);
    }
}



