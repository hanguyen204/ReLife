package com.example.btl.service;

import com.example.btl.util.FileHashUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {
    private final Path storageDir;

    public FileStorageService(@Value("${app.file.storage-dir}") String dir) throws IOException {
        this.storageDir = Paths.get(dir).toAbsolutePath().normalize();
        Files.createDirectories(this.storageDir);
    }

    public StoredFile store(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;
        try {
            String ext = extractExtension(file.getOriginalFilename());
            String name = UUID.randomUUID() + (ext.isEmpty() ? "" : ("." + ext));
            Path target = storageDir.resolve(name);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            String sha256 = FileHashUtil.sha256Hex(Files.newInputStream(target));
            return new StoredFile(target.toString(), file.getOriginalFilename(), file.getContentType(), file.getSize(), sha256);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file", e);
        }
    }

    public Resource loadAsResource(String filePath) {
        return new FileSystemResource(filePath);
    }

    private String extractExtension(String originalName) {
        if (originalName == null) return "";
        int idx = originalName.lastIndexOf('.');
        return idx > 0 ? originalName.substring(idx + 1) : "";
    }

    public record StoredFile(String path, String originalName, String contentType, long size, String sha256) {}
}


