package hr.algebra.dnd5e.server.service;

import hr.algebra.dnd5e.server.dto.campaign.CampaignEvent;
import hr.algebra.dnd5e.server.dto.character.CharacterRequest;
import hr.algebra.dnd5e.server.dto.character.CharacterResponse;
import hr.algebra.dnd5e.server.dto.character.CharacterSummary;
import hr.algebra.dnd5e.server.dto.character.HiddenRequest;
import hr.algebra.dnd5e.server.model.CampaignMember;
import hr.algebra.dnd5e.server.model.CharacterHidden;
import hr.algebra.dnd5e.server.model.GameCharacter;
import hr.algebra.dnd5e.server.repository.AccountRepository;
import hr.algebra.dnd5e.server.repository.CampaignMemberRepository;
import hr.algebra.dnd5e.server.repository.CharacterHiddenRepository;
import hr.algebra.dnd5e.server.repository.CharacterRepository;
import hr.algebra.dnd5e.server.storage.ImageStorage;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.awt.*;
import java.util.List;


@Service
@RequiredArgsConstructor
public class CharacterService {

    private final CharacterRepository characterRepository;
    private final AccountRepository accountRepository;
    private final CharacterHiddenRepository characterHiddenRepository;
    private final CampaignMemberRepository campaignMemberRepository;
    private final CampaignEventService campaignEventService;
    private final ImageStorage imageStorage;

    public List<CharacterSummary>getAll(Integer accountId){
        return characterRepository.findByAccountId(accountId).stream()
                .map(c -> new CharacterSummary(
                        c.getCharacterKey(), c.getName(),c.getRace(),c.getCharacterClass(),
                        c.getLevel(), c.getImageName(), c.getActiveDevice(), c.getUpdatedAt()
                )).toList();
    }

    public CharacterResponse get(Integer accountId, String key){
        return toResponse(find(accountId, key));
    }

    @Transactional
    public CharacterResponse save(Integer accountId, String key, String deviceId, CharacterRequest request){
        GameCharacter character = characterRepository.findByAccountIdAndCharacterKey(accountId, key)
                .orElseGet(() -> {
                    GameCharacter c = new GameCharacter();
                    c.setAccount(accountRepository.getReferenceById(accountId));
                    c.setCharacterKey(key);
                    c.setActiveDevice(deviceId);
                    return c;
                });
        if(!deviceId.equals(character.getActiveDevice())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Device already in use");
        }

        character.setName(request.name());
        character.setRace(request.race());
        character.setCharacterClass(request.characterClass());
        character.setLevel(request.level());
        character.setData(request.data().toString());

        GameCharacter saved = characterRepository.save(character);
        notifyCampaigns(saved, "character-updated");
        return toResponse(saved);
    }

    @Transactional
    public CharacterResponse activate (Integer accountId, String key, String deviceId){
        GameCharacter character = find(accountId, key);
        character.setActiveDevice(deviceId);
        return toResponse(character);
    }

    @Transactional public void delete(Integer accountId, String key){
        GameCharacter character = find(accountId, key);

        notifyCampaigns(character, "character-removed");

        characterHiddenRepository.deleteByCharacterId(character.getId());
        campaignMemberRepository.clearCharacter(character.getId());
        characterRepository.delete(character);
        imageStorage.delete(character.getImageName());
    }

    private GameCharacter find(Integer accountId, String key){
        return characterRepository.findByAccountIdAndCharacterKey(accountId, key)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Character not found"));
    }

    private CharacterResponse toResponse(GameCharacter c){
        return new CharacterResponse(
                c.getCharacterKey(), c.getName(), c.getRace(), c.getCharacterClass(), c.getLevel(),
                c.getData(), c.getImageName(), c.getActiveDevice(), c.getUpdatedAt()
        );
    }

    @Transactional
    public List<String>setHidden(Integer accountId, String key, HiddenRequest request) {
        GameCharacter character = find(accountId, key);

        characterHiddenRepository.deleteByCharacterId(character.getId());

        List<String> properties = request.properties().stream().distinct().toList();
        for (String property : properties) {
            CharacterHidden hidden = new CharacterHidden();
            hidden.setCharacter(character);
            hidden.setProperty(property);
            characterHiddenRepository.save(hidden);

        }
        notifyCampaigns(character, "character-updated");
        return properties;
    }

    public List<String>getHidden(Integer accountId, String key){
        GameCharacter character = find(accountId, key);
        return characterHiddenRepository.findByCharacterId(character.getId()).stream()
                .map(CharacterHidden::getProperty)
                .toList();
    }




    private void notifyCampaigns(GameCharacter character, String type) {
        for (CampaignMember member : campaignMemberRepository.findByCharacterId(character.getId())) {
            campaignEventService.send(member.getCampaign().getId(), new CampaignEvent(type, character.getCharacterKey()));
        }
    }

    @Transactional
    public CharacterResponse setImage(Integer accountId, String key, MultipartFile file){
        GameCharacter character = find(accountId, key);

        String oldImage = character.getImageName();
        character.setImageName(imageStorage.save(file));
        imageStorage.delete(oldImage);

        notifyCampaigns(character, "character-updated");
        return toResponse(character);
    }
}
