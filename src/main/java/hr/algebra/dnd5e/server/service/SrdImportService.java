package hr.algebra.dnd5e.server.service;


import hr.algebra.dnd5e.server.model.Content;
import hr.algebra.dnd5e.server.model.ContentType;
import hr.algebra.dnd5e.server.repository.ContentRepository;
import hr.algebra.dnd5e.server.repository.ContentTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j

public class SrdImportService {

    private static final String SOURCE = "srd";

    private final ContentRepository contentRepository;
    private final ContentTypeRepository contentTypeRepository;
    private final RestClient restClient = RestClient.create("https://www.dnd5eapi.co");

    public void importType(String typeName, String endpoint){
        ContentType type = contentTypeRepository.findByName(typeName).orElseThrow();
        Set<String> existing = contentRepository.findKeysBySource(SOURCE);

        ApiList list =  restClient.get()
                .uri("/api/2014/" + endpoint)
                .retrieve()
                .body(ApiList.class);

        List<Content> contents = new ArrayList<>();
        for (ApiRef ref : list.results()){
            if(existing.contains(ref.index())){
                continue;
            }

            String data = restClient.get().uri(ref.url).retrieve().body(String.class);

            Content c = new Content();
            c.setContentKey(ref.index());
            c.setSourceKey(SOURCE);
            c.setContentType(type);
            c.setName(ref.name);
            c.setData(data);
            contents.add(c);
        }
            contentRepository.saveAll(contents);
        log.info("Imported {} {}s", typeName, contents.size( ));

    }
    record ApiList(int count, List<ApiRef> results){}
    record ApiRef(String index,String name, String url){}
}
