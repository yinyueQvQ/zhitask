package cs.sbs.web.personalprojectweb2026.service;

import cs.sbs.web.personalprojectweb2026.common.ErrorCode;
import cs.sbs.web.personalprojectweb2026.config.AppProperties;
import cs.sbs.web.personalprojectweb2026.dto.file.FileUploadResponse;
import cs.sbs.web.personalprojectweb2026.exception.BusinessException;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LocalFileStorageService implements FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "txt", "jpg", "jpeg", "png", "gif", "pdf", "doc", "docx", "md"
    );

    private final Path uploadRoot;
    private final long maxFileSize;
    private final ConcurrentHashMap<String, FileMetadata> metadataStore = new ConcurrentHashMap<>();

    public LocalFileStorageService(AppProperties appProperties) throws IOException {
        this.uploadRoot = Path.of(appProperties.getUpload().getDir()).toAbsolutePath().normalize();
        this.maxFileSize = appProperties.getUpload().getMaxSize();
        Files.createDirectories(uploadRoot);
    }

    @Override
    public FileUploadResponse store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED, "上传文件不能为空");
        }
        if (file.getSize() > maxFileSize) {
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED, "上传文件超过大小限制");
        }

        String originalFilename = StringUtils.cleanPath(
                file.getOriginalFilename() == null ? "unknown" : file.getOriginalFilename()
        );
        validateExtension(originalFilename);

        String fileId = UUID.randomUUID().toString();
        Path target = uploadRoot.resolve(fileId);
        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED, "文件保存失败");
        }

        String contentType = file.getContentType() == null ? "application/octet-stream" : file.getContentType();
        metadataStore.put(fileId, new FileMetadata(originalFilename, contentType, target));
        return new FileUploadResponse(fileId, originalFilename, file.getSize(), contentType);
    }

    @Override
    public StoredFile load(String fileId) {
        FileMetadata metadata = metadataStore.get(fileId);
        if (metadata == null || !Files.exists(metadata.storedPath())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文件不存在: " + fileId);
        }
        Resource resource = new FileSystemResource(metadata.storedPath());
        return new StoredFile(resource, metadata.originalFilename(), metadata.contentType());
    }

    @Override
    public boolean exists(String fileId) {
        FileMetadata metadata = metadataStore.get(fileId);
        return metadata != null && Files.exists(metadata.storedPath());
    }

    private void validateExtension(String filename) {
        String extension = extractExtension(filename);
        if (extension.isEmpty() || !ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED, "不支持的文件类型: " + extension);
        }
    }

    private String extractExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private record FileMetadata(String originalFilename, String contentType, Path storedPath) {
    }
}
