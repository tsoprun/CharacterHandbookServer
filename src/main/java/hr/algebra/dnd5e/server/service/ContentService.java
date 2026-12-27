package hr.algebra.dnd5e.server.service;

import hr.algebra.dnd5e.server.dto.campaign.CampaignEvent;
import hr.algebra.dnd5e.server.dto.content.ContentRequest;
import hr.algebra.dnd5e.server.dto.content.ContentResponse;
import hr.algebra.dnd5e.server.model.CampaignContent;
import hr.algebra.dnd5e.server.model.Content;
import hr.algebra.dnd5e.server.model.ContentType;
import hr.algebra.dnd5e.server.repository.*;
import hr.algebra.dnd5e.server.storage.ImageStorage;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;


import java.util.List;

@Service
@RequiredArgsConstructor

public class ContentService {

    private final ContentRepository contentRepository;
    private final ContentTypeRepository contentTypeRepository;
    private final AccountRepository accountRepository;
    private final CampaignContentMemberRepository campaignContentMemberRepository;
    private final CampaignContentRepository campaignContentRepository;
    private final CampaignEventService campaignEventService;
    private final ImageStorage imageStorage;


    public List<ContentResponse> getVisible(String type, Integer accountId){
        return contentRepository.findVisible(type, accountId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ContentResponse save(Integer accountId, String source, String key, ContentRequest request){
        if("srd".equals(source)){
            throw  new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot edit content from SRD");
        }
        ContentType type = contentTypeRepository.findByName(request.type())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid content type"));

        Content content = contentRepository.findByAccountIdAndSourceKeyAndContentKey(accountId, source, key)
                .orElseGet(()-> {
                    Content c = new Content();
                    c.setAccount(accountRepository.getReferenceById(accountId));
                    c.setSourceKey(source);
                    c.setContentKey(key);
                    return c;
                });

        content.setContentType(type);
        content.setName(request.name());
        content.setData(request.data().toString());


        Content saved = contentRepository.save(content);
        for (CampaignContent share : campaignContentRepository.findByContentId(saved.getId())) {
            campaignEventService.send(share.getCampaign().getId(), new CampaignEvent("content-updated", saved.getContentKey()));
        }
        return toResponse(saved);
    }

    @Transactional
    public void delete(Integer accountId, String source, String key) {
        Content content = contentRepository.findByAccountIdAndSourceKeyAndContentKey(accountId, source, key)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Desn't exist"));

        for (CampaignContent share : campaignContentRepository.findByContentId(content.getId())) {
            campaignEventService.send(share.getCampaign().getId(), new CampaignEvent("content-deleted", content.getContentKey()));
        }


        campaignContentMemberRepository.deleteByContentId(content.getId());
        campaignContentRepository.deleteByContentId(content.getId());
        contentRepository.delete(content);

        imageStorage.delete(content.getImageName());

    }

    private ContentResponse toResponse(Content c) {
        return new ContentResponse(
                        c.getContentKey(),
                        c.getSourceKey(),
                        c.getContentType().getName(),
                        c.getName(),
                        c.getData(),
                        c.getImageName());
    }


    @Transactional
    public ContentResponse setImage(Integer accountId, String source, String key, MultipartFile file){
        Content content = contentRepository.findByAccountIdAndSourceKeyAndContentKey(accountId, source, key)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Desn't exist"));

        String oldImage = content.getImageName();
        content.setImageName(imageStorage.save(file));
        imageStorage.delete(oldImage);

        for (CampaignContent share : campaignContentRepository.findByContentId(content.getId())) {
            campaignEventService.send(share.getCampaign().getId(), new CampaignEvent("content-updated", content.getContentKey()));
        }
        return toResponse(content);
    }

}
