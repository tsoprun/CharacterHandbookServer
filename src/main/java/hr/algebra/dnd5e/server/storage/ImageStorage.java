package hr.algebra.dnd5e.server.storage;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface ImageStorage {
    String save(MultipartFile file);
    Resource load(String name);
    void delete(String name);
}
