package hr.algebra.dnd5e.server.controller;

import hr.algebra.dnd5e.server.dto.ContentResponse;
import hr.algebra.dnd5e.server.repository.ContentRepository;
import hr.algebra.dnd5e.server.service.ContentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
}
