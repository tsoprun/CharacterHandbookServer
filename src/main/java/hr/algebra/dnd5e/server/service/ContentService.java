package hr.algebra.dnd5e.server.service;

import hr.algebra.dnd5e.server.dto.ContentResponse;
import hr.algebra.dnd5e.server.repository.ContentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
@RequiredArgsConstructor

public class ContentService {

    private final ContentRepository contentRepository;

    public List<ContentResponse> getVisible(String type, Integer accoundId){
        return contentRepository.findVisible(type, accoundId).stream()
                .map(c-> new ContentResponse(
                        c.getContentKey(),
                        c.getSourceKey(),
                        c.getContentType().getName(),
                        c.getName(),
                        c.getData(),
                        c.getImageName()
                )).toList();
    }
}
