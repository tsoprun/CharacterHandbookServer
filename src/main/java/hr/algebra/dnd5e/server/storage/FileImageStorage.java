package hr.algebra.dnd5e.server.storage;


import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import java.nio.file.Path;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

@Component
public class FileImageStorage implements ImageStorage{
    private static final Map<String, String>ALLOWED_TYPES =
            Map.of("image/jpeg",
                    "jpg",
                    "image/png",
                    "png",
                    "image/webp",
                    "webp");

    private final Path root;

    public FileImageStorage(@Value("${app.images.path}") String path)throws IOException {
        this.root = Paths.get(path).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    @Override
    public String save(MultipartFile file) {
        String ext = ALLOWED_TYPES.get(file.getContentType());
        if(ext == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Must be jpg, png or webp");
        }
        String name = UUID.randomUUID().toString() + "." + ext;

        try{
            file.transferTo(root.resolve(name));
        }catch (IOException e){
            throw new UncheckedIOException(e);
        }
        return name;
    }

    @Override
    public Resource load(String name) {
        Path file = root.resolve(name).normalize();
        if(!file.startsWith(root) || !Files.exists(file)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "image not found");
        }
        return new FileSystemResource(file);
    }

    @Override
    public void delete(String name) {
    if (name==null){
        return;
    }
    try{
        Files.deleteIfExists(root.resolve(name).normalize());
    }catch (IOException e){}
    }
}
