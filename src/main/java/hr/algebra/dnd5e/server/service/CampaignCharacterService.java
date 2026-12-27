package hr.algebra.dnd5e.server.service;

import hr.algebra.dnd5e.server.dto.campaign.CampaignEvent;
import hr.algebra.dnd5e.server.dto.campaign.character.CampaignCharacterPublishRequest;
import hr.algebra.dnd5e.server.dto.campaign.character.CampaignCharacterResponse;
import hr.algebra.dnd5e.server.model.Campaign;
import hr.algebra.dnd5e.server.model.CampaignMember;
import hr.algebra.dnd5e.server.model.CharacterHidden;
import hr.algebra.dnd5e.server.model.GameCharacter;
import hr.algebra.dnd5e.server.repository.CampaignMemberRepository;
import hr.algebra.dnd5e.server.repository.CampaignRepository;
import hr.algebra.dnd5e.server.repository.CharacterHiddenRepository;
import hr.algebra.dnd5e.server.repository.CharacterRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.List;

@Service
@RequiredArgsConstructor

public class CampaignCharacterService {
    private final CampaignService campaignService;
    private final CampaignMemberRepository campaignMemberRepository;
    private final CharacterHiddenRepository characterHiddenRepository;
    private final CharacterRepository characterRepository;
    private final ObjectMapper objectMapper;

    private final CampaignAccessService campaignAccessService;
    private final CampaignEventService campaignEventService;

    @Transactional
    public void publish(Integer accountId,Integer campaignId, CampaignCharacterPublishRequest request){
        CampaignMember member = findMember(accountId, campaignId);

        GameCharacter character = characterRepository.findByAccountIdAndCharacterKey(accountId, request.characterKey())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Character not found"));


        member.setCharacter(character);

        campaignEventService.send(campaignId, new CampaignEvent("character-published", character.getCharacterKey()));
    }

    @Transactional
    public void remove(Integer accountId, Integer campaignId){
        CampaignMember member = findMember(accountId, campaignId);

        if (member.getCharacter() != null) {
            campaignEventService.send(campaignId, new CampaignEvent("character-removed", member.getCharacter().getCharacterKey()));
        }
        member.setCharacter(null);
    }

    public List<CampaignCharacterResponse>getAll(Integer accountId, Integer campaignId){
        campaignAccessService.findWithAccess( campaignId,accountId);

        return campaignMemberRepository.findByCampaignId(campaignId).stream()
                .filter(m->m.getCharacter() != null)
                .map(m->toResponse(m, accountId))
                .toList();

    }


    private CampaignCharacterResponse toResponse(CampaignMember member, Integer accountId) {
        GameCharacter c = member.getCharacter();
        boolean owner = member.getAccount().getId().equals(accountId);

        List <String>hidden = characterHiddenRepository.findByCharacterId(c.getId()).stream()
                .map(CharacterHidden::getProperty)
                .toList();

        String data = owner ? c.getData() : removeHidden(c.getData(), hidden);

        return new CampaignCharacterResponse(
                member.getAccount().getId(),
                member.getAccount().getUsername(),
                c.getCharacterKey(),
                c.getName(),
                c.getRace(),
                c.getCharacterClass(),
                c.getLevel(),
                data,
                c.getImageName(),
                hidden,
                c.getUpdatedAt());
    }

    private String removeHidden(String data, List<String> hidden) {
        if(hidden.isEmpty()){
            return data;
        }
        ObjectNode note = (ObjectNode) objectMapper.readTree(data);
        hidden.forEach(note::remove);
        return note.toString();
    }


    private CampaignMember findMember(Integer accountId, Integer campaignId) {
        return campaignMemberRepository.findByCampaignIdAndAccountId(campaignId, accountId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Member not found"));
    }

}
