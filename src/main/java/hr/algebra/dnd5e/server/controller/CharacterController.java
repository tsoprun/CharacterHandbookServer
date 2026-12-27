package hr.algebra.dnd5e.server.controller;


import hr.algebra.dnd5e.server.dto.character.CharacterRequest;
import hr.algebra.dnd5e.server.dto.character.CharacterResponse;
import hr.algebra.dnd5e.server.dto.character.CharacterSummary;
import hr.algebra.dnd5e.server.dto.character.HiddenRequest;
import hr.algebra.dnd5e.server.service.CharacterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/characters")
@RequiredArgsConstructor
public class CharacterController {

    private final CharacterService characterService;

    @GetMapping
    public List<CharacterSummary> getAll(@AuthenticationPrincipal Integer accountId){
        return characterService.getAll(accountId);
    }

    @GetMapping("/{key}")
    public CharacterResponse get(@AuthenticationPrincipal Integer accountId,
                                 @PathVariable String key){
        return characterService.get(accountId, key);
    }

    @PutMapping("/{key}")
    public CharacterResponse save(@AuthenticationPrincipal Integer accountId,
                                  @PathVariable String key,
                                  @RequestHeader("X-Device-Id") String deviceId,
                                  @Valid @RequestBody CharacterRequest request){
        return characterService.save(accountId, key, deviceId, request);
    }

    @PostMapping("/{key}/activate")
    public CharacterResponse activate(@AuthenticationPrincipal Integer accountId,
                                      @PathVariable String key,
                                      @RequestHeader("X-Device-Id") String deviceId){
        return characterService.activate(accountId, key, deviceId);
    }

    @DeleteMapping("/{key}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Integer accountId,
                       @PathVariable String key){
        characterService.delete(accountId, key);
    }



    @GetMapping("/{key}/hidden")
    public List<String> getHidden(@AuthenticationPrincipal Integer accountId,
                                 @PathVariable String key){
        return characterService.getHidden(accountId, key);
    }

    @PutMapping("/{key}/hidden")
    public List<String> setHidden (@AuthenticationPrincipal Integer accountId,
                                   @PathVariable String key,
                                   @Valid @RequestBody HiddenRequest request) {
        return characterService.setHidden(accountId, key, request);
    }




    @PutMapping(value="/{key}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CharacterResponse setImage(@AuthenticationPrincipal Integer accountId,
                                      @PathVariable String key,
                                      @RequestPart("file") MultipartFile file
                                      ){
        return characterService.setImage(accountId, key, file);
    }

}
