package com.fooddonation.controller;

import com.fooddonation.service.ImageStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

// PB-07: shows a food image, e.g. <img src="http://localhost:8080/api/images/donation-12-1732800000000.jpg">
// Public (no login), so the <img> tag can load it
@RestController
public class ImageController {

    private final ImageStorageService imageStorage;

    public ImageController(ImageStorageService imageStorage) {
        this.imageStorage = imageStorage;
    }

    @GetMapping("/api/images/{fileName}")
    public ResponseEntity<Resource> image(@PathVariable String fileName) {
        MediaType type = fileName.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(type).body(imageStorage.load(fileName));
    }
}
