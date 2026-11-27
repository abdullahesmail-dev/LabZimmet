
package com.labzimmet.controller;

import com.labzimmet.service.EquipmentPhotoService;
import com.labzimmet.service.ImageStorageService;

import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
public class EquipmentPhotoController {

    private final EquipmentPhotoService photoService;
    private final ImageStorageService storage;

    public EquipmentPhotoController(
            EquipmentPhotoService photoService,
            ImageStorageService storage) {

        this.photoService = photoService;
        this.storage = storage;
    }

    @PostMapping(
        value = "/yonetim/api/ekipmanlar/{id}/foto",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public Map<String, String> uploadPhoto(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {

        String filename = photoService.updatePhoto(
            id,
            file
        );

        return Map.of(
            "message", "Fotoğraf kaydedildi.",
            "imageUrl", "/uploads/equipment/" + filename
        );
    }

    @GetMapping("/uploads/equipment/{filename:.+}")
    public ResponseEntity<Resource> showPhoto(
            @PathVariable String filename) {

        Resource resource;

        try {
            resource = storage.load(filename);
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.notFound().build();
        }

        MediaType mediaType;

        if (filename.endsWith(".png")) {
            mediaType = MediaType.IMAGE_PNG;
        } else if (filename.endsWith(".webp")) {
            mediaType = MediaType.parseMediaType("image/webp");
        } else {
            mediaType = MediaType.IMAGE_JPEG;
        }

        
return ResponseEntity.ok()
    .contentType(mediaType)
    .cacheControl(CacheControl.noCache())
    .header("X-Content-Type-Options", "nosniff")
    .body(resource);

    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>>
            invalidPhoto(IllegalArgumentException exception) {

        return ResponseEntity.badRequest()
            .body(Map.of(
                "message", exception.getMessage()
            ));
    }
}
