package hr.algebra.dnd5e.server.service;


import hr.algebra.dnd5e.server.dto.campaign.CampaignEvent;
import hr.algebra.dnd5e.server.dto.content.CampaignContentResponse;
import hr.algebra.dnd5e.server.dto.content.CampaignContentShareRequest;
import hr.algebra.dnd5e.server.dto.content.ContentRequest;
import hr.algebra.dnd5e.server.dto.content.ContentResponse;
import hr.algebra.dnd5e.server.model.*;
import hr.algebra.dnd5e.server.repository.*;
import jakarta.persistence.PreUpdate;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CampaignContentService {
    private final CampaignAccessService campaignAccessService;
    private final CampaignContentRepository campaignContentRepository;
    private final CampaignContentMemberRepository campaignContentMemberRepository;
    private final CampaignMemberRepository campaignMemberRepository;
    private final ContentRepository contentRepository;
    private final AccountRepository accountRepository;
    private final CampaignEventService campaignEventService;


    @Transactional
    public CampaignContentResponse share(Integer accountId, Integer campaignId, CampaignContentShareRequest request) {
        Campaign campaign = campaignAccessService.findWithAccess(campaignId, accountId);

        if ("srd".equals(request.source())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "SRD content can't be shared");
        }

        Content content = contentRepository.findByAccountIdAndSourceKeyAndContentKey(accountId, request.source(), request.key())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Content not found"));

        List<Integer> memberIds = request.memberIds() == null ? List.of() : request.memberIds().stream().distinct().toList();

        for (Integer memberId : memberIds) {
            if (!campaignMemberRepository.existsByCampaignIdAndAccountId(campaignId, memberId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Account " + memberId + " is not a member of this campaign");
            }
        }

        CampaignContent share = campaignContentRepository.findByCampaignIdAndContentId(campaignId, content.getId())
                .orElse(null);

        if (share == null) {
            if (!request.sharedWithAll() && memberIds.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose members or share with everyone");
            }
            share = new CampaignContent();
            share.setCampaign(campaign);
            share.setContent(content);
            share.setSharedBy(accountRepository.getReferenceById(accountId));
        }

        if (request.sharedWithAll()) {
            share.setSharedWithAll(true);
        }
        campaignContentRepository.save(share);

        if (!share.isSharedWithAll()) {
            for (Integer memberId : memberIds) {
                if (!campaignContentMemberRepository.existsByCampaignContentIdAndAccountId(share.getId(), memberId)) {
                    CampaignContentMember member = new CampaignContentMember();
                    member.setCampaignContent(share);
                    member.setAccount(accountRepository.getReferenceById(memberId));
                    campaignContentMemberRepository.save(member);
                }
            }
        }

        campaignEventService.send(campaignId, new CampaignEvent("content-shared", content.getContentKey()));

        return toResponse(share);
    }

    public List<CampaignContentResponse> getAll(Integer accountId, Integer campaignId) {
        Campaign campaign = campaignAccessService.findWithAccess(campaignId, accountId);

        List<CampaignContent> shares = campaignAccessService.isGameMaster(campaign, accountId)
                ? campaignContentRepository.findByCampaignId(campaignId)
                : campaignContentRepository.findVisible(campaignId, accountId);

        return shares.stream().map(this::toResponse).toList();
    }

    private CampaignContentResponse toResponse(CampaignContent share) {
        List<Integer> memberIds = share.isSharedWithAll()
                ? List.of()
                : campaignContentMemberRepository.findByCampaignContentId(share.getId()).stream()
                .map(m -> m.getAccount().getId())
                .toList();

        return new CampaignContentResponse(
                share.getId(),
                toContentResponse(share.getContent()),
                share.getSharedBy().getId(),
                share.getSharedBy().getUsername(),
                share.isSharedWithAll(),
                memberIds,
                share.getSharedAt());
    }

    private ContentResponse toContentResponse(Content c) {
        return new ContentResponse(
                c.getContentKey(),
                c.getSourceKey(),
                c.getContentType().getName(),
                c.getName(),
                c.getData(),
                c.getImageName());
    }

}
