package hr.algebra.dnd5e.server.controller;


import hr.algebra.dnd5e.server.dto.content.CampaignContentResponse;
import hr.algebra.dnd5e.server.dto.content.CampaignContentShareRequest;
import hr.algebra.dnd5e.server.model.CampaignContent;
import hr.algebra.dnd5e.server.service.CampaignContentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/campaigns/{campaignId}/content")
@RequiredArgsConstructor

public class CampaignContentController {
    private final CampaignContentService campaignContentService;

    @GetMapping
    public List<CampaignContentResponse> getAll(@AuthenticationPrincipal Integer accountId,
                                                @PathVariable Integer campaignId){
        return campaignContentService.getAll(accountId, campaignId);
    }

    @PutMapping
    public CampaignContentResponse share (@AuthenticationPrincipal Integer accountId,
                                          @PathVariable Integer campaignId,
                                          @Valid @RequestBody CampaignContentShareRequest request){
        return campaignContentService.share(accountId, campaignId, request);

    }
}
