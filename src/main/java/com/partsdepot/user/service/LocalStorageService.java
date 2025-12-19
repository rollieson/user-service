package com.partsdepot.user.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.springframework.util.StringUtils;

@Service
public class LocalStorageService {

    private final Path rootLocation;

    public LocalStorageService(@Value("${storage.upload-dir}") String uploadDir) {
        this.rootLocation = Paths.get(uploadDir);
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage location", e);
        }
    }

    public String store(MultipartFile file) {
        String filename = StringUtils.cleanPath(file.getOriginalFilename());
        try {
            if (file.isEmpty()) {
                throw new RuntimeException("Failed to store empty file " + filename);
            }
            if (filename.contains("..")) {
                // This is a security check
                throw new RuntimeException(
                        "Cannot store file with relative path outside current directory "
                                + filename);
            }

            // Generate a unique filename
            String extension = StringUtils.getFilenameExtension(filename);
            String uniqueFilename = UUID.randomUUID().toString() + "." + extension;

            try (InputStream inputStream = file.getInputStream()) {
                Path destinationFile = this.rootLocation.resolve(uniqueFilename);
                Files.copy(inputStream, destinationFile,
                    StandardCopyOption.REPLACE_EXISTING);
                return uniqueFilename;
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file " + filename, e);
        }
    }
}
