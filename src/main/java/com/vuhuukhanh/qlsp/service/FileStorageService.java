package com.vuhuukhanh.qlsp.service;

import com.vuhuukhanh.qlsp.exception.AppException;
import com.vuhuukhanh.qlsp.exception.ErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    public static final String PRODUCT_FOLDER = "products";
    public static final String CATEGORY_FOLDER = "categories";
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/png", "image/jpeg", "image/webp");
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".png", ".jpg", ".jpeg", ".webp");

    private final Path uploadRoot;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public StoredFile store(MultipartFile file) {
        return store(file, "");
    }

    public StoredFile store(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new AppException(ErrorCode.FILE_EMPTY);
        }
        validateImageFile(file);
        try {
            Path uploadDirectory = uploadRoot.resolve(folder).normalize();
            Files.createDirectories(uploadDirectory);
            String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "image" : file.getOriginalFilename());
            String uuid = UUID.randomUUID().toString();
            String extension = extensionOf(originalName);
            String storedName = uuid + extension;
            Path target = uploadDirectory.resolve(storedName).normalize();
            file.transferTo(target);
            return new StoredFile(originalName, uuid, urlOf(folder, storedName), target.toString());
        } catch (IOException exception) {
            throw new AppException(ErrorCode.FILE_STORE_FAILED, file.getOriginalFilename());
        }
    }

    private void validateImageFile(MultipartFile file) {
        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        if (!isAllowedContentType(file.getContentType()) || !isAllowedExtension(originalName)) {
            throw new AppException(ErrorCode.FILE_TYPE_INVALID, originalName);
        }
    }

    private boolean isAllowedContentType(String contentType) {
        return contentType != null && ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT));
    }

    private boolean isAllowedExtension(String fileName) {
        String extension = extensionOf(fileName).toLowerCase(Locale.ROOT);
        return ALLOWED_EXTENSIONS.contains(extension);
    }

    private String extensionOf(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dotIndex);
    }

    private String urlOf(String folder, String storedName) {
        if (!StringUtils.hasText(folder)) {
            return "/uploads/" + storedName;
        }
        return "/uploads/" + folder + "/" + storedName;
    }

    @Getter
    @AllArgsConstructor
    public static class StoredFile {

        private String name;
        private String uuid;
        private String url;
        private String path;
    }
}
