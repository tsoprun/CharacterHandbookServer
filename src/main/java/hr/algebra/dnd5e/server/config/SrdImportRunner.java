package hr.algebra.dnd5e.server.config;

import hr.algebra.dnd5e.server.repository.ContentRepository;
import hr.algebra.dnd5e.server.service.SrdImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor

public class SrdImportRunner implements ApplicationRunner {

    private final SrdImportService srdImportService;

    @Override
    public void run(ApplicationArguments args){

        srdImportService.importType("Spell", "spells");
        srdImportService.importType("Feat", "feats");
        srdImportService.importType("Race", "races");
        srdImportService.importType("Class", "classes");
        srdImportService.importType("Subclass", "subclasses");
        srdImportService.importType("Item", "equipment");
        srdImportService.importType("Item", "magic-items");
        srdImportService.importType("Subrace", "subraces");
        srdImportService.importType("Trait", "traits");
    }
}
