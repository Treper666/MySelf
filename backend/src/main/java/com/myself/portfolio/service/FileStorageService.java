package com.myself.portfolio.service;

import com.myself.portfolio.dto.UploadResponse;
import com.myself.portfolio.entity.UploadedFile;
import com.myself.portfolio.exception.ApiException;
import com.myself.portfolio.repository.UploadedFileRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    private static final Set<String> IMAGE_TYPES = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");

    private final Path root;
    private final UploadedFileRepository uploadedFileRepository;

    public FileStorageService(
        @Value("${app.upload-dir:./uploads}") String uploadDir,
        UploadedFileRepository uploadedFileRepository
    ) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.uploadedFileRepository = uploadedFileRepository;
        try {
            Files.createDirectories(root);
        } catch (IOException exception) {
            throw new IllegalStateException("无法创建上传目录: " + root, exception);
        }
    }

    public UploadResponse store(MultipartFile file, String type) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "请选择要上传的文件");
        }

        String contentType = Optional.ofNullable(file.getContentType()).orElse("").toLowerCase(Locale.ROOT);
        String originalName = Optional.ofNullable(file.getOriginalFilename()).orElse("file");
        String extension = extensionOf(originalName);
        String normalizedType = type == null ? "image" : type.toLowerCase(Locale.ROOT);

        if ("resume".equals(normalizedType)) {
            if (!"application/pdf".equals(contentType) && !"pdf".equals(extension)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "简历仅支持 PDF 文件");
            }
            extension = "pdf";
        } else {
            if (!IMAGE_TYPES.contains(contentType) && !IMAGE_EXTENSIONS.contains(extension)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "仅支持 JPG、PNG、WebP、GIF 图片");
            }
            if (!IMAGE_EXTENSIONS.contains(extension)) {
                extension = switch (contentType) {
                    case "image/jpeg" -> "jpg";
                    case "image/png" -> "png";
                    case "image/webp" -> "webp";
                    case "image/gif" -> "gif";
                    default -> "png";
                };
            }
        }

        String storedName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path target = root.resolve(storedName).normalize();
        if (!target.startsWith(root)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "非法文件名");
        }

        try {
            file.transferTo(target);
        } catch (IOException exception) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "文件保存失败");
        }

        UploadedFile record = new UploadedFile();
        record.setOriginalName(originalName);
        record.setStoredName(storedName);
        record.setContentType(contentType);
        record.setSizeBytes(file.getSize());
        String url = "/uploads/" + storedName;
        record.setUrl(url);
        record.setCreatedAt(Instant.now());
        uploadedFileRepository.save(record);

        return new UploadResponse(url, originalName, file.getSize(), contentType);
    }

    private String extensionOf(String filename) {
        int index = filename.lastIndexOf('.');
        if (index < 0 || index == filename.length() - 1) {
            return "";
        }
        String extension = filename.substring(index + 1).toLowerCase(Locale.ROOT);
        return extension.length() <= 8 ? extension : "";
    }
}