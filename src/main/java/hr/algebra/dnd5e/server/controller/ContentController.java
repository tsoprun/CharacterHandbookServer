package hr.algebra.dnd5e.server.controller;

import hr.algebra.dnd5e.server.dto.character.CharacterResponse;
import hr.algebra.dnd5e.server.dto.content.ContentRequest;
import hr.algebra.dnd5e.server.dto.content.ContentResponse;
import hr.algebra.dnd5e.server.service.ContentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/content")
@RequiredArgsConstructor

public class ContentController {
    private final ContentService contentService;

    @GetMapping
    public List<ContentResponse> getAll(@RequestParam String type,
                                        @AuthenticationPrincipal Integer accountId){
        return contentService.getVisible(type, accountId);
    }

    @PutMapping("{source}/{key}")
    public ContentResponse save (@AuthenticationPrincipal Integer accountId,
                                 @PathVariable String source,
                                 @PathVariable String key,
                                 @Valid @RequestBody ContentRequest request) {
        return contentService.save(accountId, source, key, request);
    }

    @DeleteMapping("/{source}/{key}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Integer accountId,
                       @PathVariable String source,
                       @PathVariable String key){
        contentService.delete(accountId,source,key);
        }



    @PutMapping(value="/{key}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ContentResponse setImage(@AuthenticationPrincipal Integer accountId,
                                      @PathVariable String source,
                                      @PathVariable String key,
                                      @RequestPart("file") MultipartFile file){
        return contentService.setImage(accountId, source, key, file);
    }
}
