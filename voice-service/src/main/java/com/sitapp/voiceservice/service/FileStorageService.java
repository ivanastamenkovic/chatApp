package com.sitapp.voiceservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path storageRoot;

    public FileStorageService(@Value("${voice.storage.path}") String storagePath) {
        this.storageRoot = Paths.get(storagePath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(storageRoot);
        } catch (IOException e) {
            throw new RuntimeException("Could not create the audio file storage directory.", e);
        }
    }

    public String store(MultipartFile file) {
        String extension = extractExtension(file.getOriginalFilename());
        String storedFileName = UUID.randomUUID() + (extension.isEmpty() ? "" : "." + extension);

        Path target = storageRoot.resolve(storedFileName).normalize();
        if (!target.getParent().equals(storageRoot)) {
            throw new RuntimeException("Invalid file path.");
        }

        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store the audio file.", e);
        }

        return storedFileName;
    }

    public Path resolve(String storedFileName) {
        Path path = storageRoot.resolve(storedFileName).normalize();
        if (!path.getParent().equals(storageRoot)) {
            throw new RuntimeException("Invalid file path.");
        }
        return path;
    }

    public void delete(String storedFileName) {
        try {
            Files.deleteIfExists(resolve(storedFileName));
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete the audio file.", e);
        }
    }

    public UrlResource loadAsResource(String storedFileName) {
        try {
            Path path = resolve(storedFileName);
            UrlResource resource = new UrlResource(path.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new RuntimeException("Audio file does not exist on disk.");
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid audio file path.", e);
        }
    }

    private String extractExtension(String originalFilename) {
        if (originalFilename == null || !originalFilename.contains(".")) {
            return "";
        }
        return originalFilename.substring(originalFilename.lastIndexOf('.') + 1);
    }
}