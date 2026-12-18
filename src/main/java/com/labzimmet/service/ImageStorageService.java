
package com.labzimmet.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Service
public class ImageStorageService {

    public static final String MAX_SIZE_ERROR_MESSAGE =
        "Dosya boyutu en fazla 5 MB olabilir.";

    private static final int MAX_SIZE =
        5 * 1024 * 1024;

    private final Path uploadDirectory;

    public ImageStorageService(
            @Value("${labzimmet.upload-dir:uploads/equipment}")
            String uploadDir) {

        this.uploadDirectory = Path.of(uploadDir)
            .toAbsolutePath()
            .normalize();
    }

    public String save(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                "Lütfen bir fotoğraf seçin."
            );
        }

        if (file.getSize() > MAX_SIZE) {
            throw new IllegalArgumentException(
                MAX_SIZE_ERROR_MESSAGE
            );
        }

        try {
            byte[] bytes = file.getBytes();

            if (bytes.length == 0 ||
                    bytes.length > MAX_SIZE) {
                throw new IllegalArgumentException(
                    "Geçersiz fotoğraf boyutu."
                );
            }

            String extension = detectExtension(bytes);

            if (extension == null) {
                throw new IllegalArgumentException(
                    "Yalnızca JPG, PNG ve WebP " +
                    "fotoğrafları kabul edilir."
                );
            }

            Files.createDirectories(uploadDirectory);

            String filename =
                UUID.randomUUID() + "." + extension;

            Path destination =
                uploadDirectory.resolve(filename);

            Files.write(
                destination,
                bytes,
                StandardOpenOption.CREATE_NEW
            );

            return filename;

        } catch (IOException exception) {
            throw new IllegalStateException(
                "Fotoğraf kaydedilemedi.",
                exception
            );
        }
    }

    private String detectExtension(byte[] data) {

        // JPEG
        if (data.length >= 3 &&
                (data[0] & 0xff) == 0xff &&
                (data[1] & 0xff) == 0xd8 &&
                (data[2] & 0xff) == 0xff) {
            return "jpg";
        }

        // PNG
        byte[] pngSignature = {
            (byte) 0x89, 0x50, 0x4e, 0x47,
            0x0d, 0x0a, 0x1a, 0x0a
        };

        if (data.length >= 8) {

            boolean png = true;

            for (int i = 0; i < 8; i++) {
                if (data[i] != pngSignature[i]) {
                    png = false;
                    break;
                }
            }

            if (png) {
                return "png";
            }
        }

        // WEBP: RIFF....WEBP
        if (data.length >= 12 &&
                data[0] == 'R' &&
                data[1] == 'I' &&
                data[2] == 'F' &&
                data[3] == 'F' &&
                data[8] == 'W' &&
                data[9] == 'E' &&
                data[10] == 'B' &&
                data[11] == 'P') {
            return "webp";
        }

        return null;
    }

    public Resource load(String filename) {

        if (!isValidFilename(filename)) {
            throw new IllegalArgumentException(
                "Geçersiz dosya adı."
            );
        }

        Path path = uploadDirectory.resolve(filename)
            .normalize();

        if (!path.startsWith(uploadDirectory) ||
                !Files.isRegularFile(path)) {
            throw new IllegalArgumentException(
                "Fotoğraf bulunamadı."
            );
        }

        return new FileSystemResource(path);
    }

    public void deleteQuietly(String filename) {

        if (!isValidFilename(filename)) {
            return;
        }

        try {
            Files.deleteIfExists(
                uploadDirectory.resolve(filename)
            );
        } catch (IOException ignored) {
            // File cleanup can be retried later.
        }
    }

    private boolean isValidFilename(String filename) {

        return filename != null &&
            filename.matches(
                "[0-9a-fA-F-]{36}\\.(jpg|png|webp)"
            );
    }
}
