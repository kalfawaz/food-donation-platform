package com.fooddonation.service;

import com.fooddonation.exception.BadRequestException;
import com.fooddonation.exception.NotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

// PB-07: saves food images in a folder on the server and reads them back
@Service
public class ImageStorageService {

    // Only JPG and PNG are accepted (the size limit of 2 MB is in application.properties)
    private static final Map<String, String> ALLOWED_TYPES = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png");

    private final Path uploadDir;

    public ImageStorageService(@Value("${app.upload-dir}") String uploadDir) throws IOException {
        this.uploadDir = Path.of(uploadDir).toAbsolutePath();
        Files.createDirectories(this.uploadDir);
    }

    // Returns the saved file name, e.g. donation-12-1732800000000.jpg
    public String saveDonationImage(Long donationId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please choose an image");
        }
        String extension = ALLOWED_TYPES.get(file.getContentType());
        if (extension == null) {
            throw new BadRequestException("Only JPG and PNG images are allowed");
        }
        String fileName = "donation-" + donationId + "-" + System.currentTimeMillis() + "." + extension;
        try {
            file.transferTo(uploadDir.resolve(fileName));
        } catch (IOException e) {
            throw new BadRequestException("Could not save the image");
        }
        return fileName;
    }

    public Resource load(String fileName) {
        // Only simple file names, so nobody can read other files with "../"
        if (!fileName.matches("[A-Za-z0-9._-]+")) {
            throw new NotFoundException("Image not found");
        }
        Path file = uploadDir.resolve(fileName);
        if (!Files.exists(file)) {
            throw new NotFoundException("Image not found");
        }
        return new FileSystemResource(file);
    }
}
