package cs.sbs.web.personalprojectweb2026.dto.file;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadResponse {

    private String fileId;
    private String originalFilename;
    private long size;
    private String contentType;
}
