package com.biotracker.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path root;

    public FileStorageService(@Value("${app.upload-dir:uploads}") String uploadDir) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    /** Saves the PDF under a random name and returns that stored name. */
    public String savePdf(MultipartFile file) {
        try {
            Files.createDirectories(root);
            String storedName = UUID.randomUUID() + ".pdf";
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, root.resolve(storedName));
            }
            return storedName;
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store the uploaded file");
        }
    }
}
