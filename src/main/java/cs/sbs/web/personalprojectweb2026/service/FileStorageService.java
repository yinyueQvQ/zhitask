package cs.sbs.web.personalprojectweb2026.service;

import cs.sbs.web.personalprojectweb2026.dto.file.FileUploadResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    FileUploadResponse store(MultipartFile file);

    StoredFile load(String fileId);

    boolean exists(String fileId);

    record StoredFile(Resource resource, String originalFilename, String contentType) {
    }
}
