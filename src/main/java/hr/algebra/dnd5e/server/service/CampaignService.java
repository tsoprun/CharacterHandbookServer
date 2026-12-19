package hr.algebra.dnd5e.server.service;

import hr.algebra.dnd5e.server.dto.*;
import hr.algebra.dnd5e.server.model.Campaign;
import hr.algebra.dnd5e.server.model.CampaignMember;
import hr.algebra.dnd5e.server.repository.AccountRepository;
import hr.algebra.dnd5e.server.repository.CampaignMemberRepository;
import hr.algebra.dnd5e.server.repository.CampaignRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CampaignService {

    private static final String CODE_CHARS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 6;

    private final CampaignRepository campaignRepository;
    private final CampaignMemberRepository campaignMemberRepository;
    private final AccountRepository accountRepository;
    private final SecureRandom random = new SecureRandom();

    @Transactional
    public CampaignResponse create (Integer accountId, CampaignRequest request){
        Campaign campaign = new Campaign();

        campaign.setName(request.name());
        campaign.setJoinCode(generateCode());
        campaign.setGameMaster(accountRepository.getReferenceById(accountId));
        campaignRepository.save(campaign);

        return toResponse(campaign, accountId);
    }


    @Transactional
    public CampaignResponse join(Integer accountId, JoinRequest request){
        Campaign campaign = campaignRepository.findByJoinCode(request.code().trim().toUpperCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Campaign not found"));

        if (isGameMaster(campaign, accountId) || campaignMemberRepository.existsByCampaignIdAndAccountId(campaign.getId(),accountId)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You are already a member of this campaign");
        }

        CampaignMember member = new CampaignMember();
        member.setCampaign(campaign);
        member.setAccount(accountRepository.getReferenceById(accountId));
        campaignMemberRepository.save(member);

        return toResponse(campaign, accountId);
    }

    public List<CampaignSummary>getAll(Integer accountId){
        return campaignRepository.findAllForAccount(accountId).stream()
                .map(c-> new CampaignSummary(
                        c.getId(),
                        c.getName(),
                        c.getGameMaster().getUsername(),
                        isGameMaster(c, accountId)
                )).toList();
    }

    public CampaignResponse get(Integer accountId, Integer campaignId){
        Campaign campaign=findWithAccess(campaignId, accountId);
        return toResponse(campaign, accountId);
    }

    @Transactional
    public void removeMember(Integer accountId, Integer campaignId, Integer memberAccountId){
        Campaign campaign = findWithAccess(campaignId, accountId);

        if(!isGameMaster(campaign,accountId) && !accountId.equals(memberAccountId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not a GM of this campaign");
        }
            CampaignMember member = campaignMemberRepository.findByCampaignIdAndAccountId(campaignId, memberAccountId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Member not found"));
            campaignMemberRepository.delete(member);

    }

    private Campaign findWithAccess(Integer campaignId, Integer accountId){
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Campaign not found"));

        if(!isGameMaster(campaign,accountId) && !campaignMemberRepository.existsByCampaignIdAndAccountId(campaignId, accountId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Campagin not found");
        }
        return campaign;
    }

    private boolean isGameMaster(Campaign campaign, Integer accountId) {
            return campaign.getGameMaster().getId().equals(accountId);
    }


    private CampaignResponse toResponse(Campaign campaign, Integer accountId) {
        boolean gm = isGameMaster(campaign, accountId);

        List<MemberResponse>members = campaignMemberRepository.findByCampaignId(campaign.getId()).stream()
                .map(m->new MemberResponse(
                        m.getAccount().getId(),
                        m.getAccount().getUsername(),
                        m.getCharacter() !=null ? m.getCharacter().getCharacterKey() : null))
                .toList();

        return new CampaignResponse(
                campaign.getId(),
                campaign.getName(),
                gm ? campaign.getJoinCode() : null,
                campaign.getGameMaster().getUsername(),
                gm,
                members);
    }

    private String generateCode() {
        String code;
        do{
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < CODE_LENGTH; i++) {
                sb.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
            }
            code = sb.toString();
        }while(campaignRepository.existsByJoinCode(code));
        return code;
    }
}
