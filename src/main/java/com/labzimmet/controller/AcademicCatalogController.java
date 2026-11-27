
package com.labzimmet.controller;

import com.labzimmet.service.AcademicCatalogService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/yonetim/api")
public class AcademicCatalogController {

    private final AcademicCatalogService service;

    public AcademicCatalogController(
            AcademicCatalogService service) {

        this.service = service;
    }

    public record NameRequest(String name) {}

    // Create university
    @PostMapping("/universiteler")
    public ResponseEntity<AcademicCatalogService.ItemDto>
            createUniversity(
                @RequestBody NameRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                "Üniversite adı zorunludur."
            );
        }

        var created = service.createUniversity(
            request.name()
        );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(created);
    }

    // Create department within a university
    @PostMapping(
        "/universiteler/{universityId}/bolumler"
    )
    public ResponseEntity<AcademicCatalogService.ItemDto>
            createDepartment(
                @PathVariable Long universityId,
                @RequestBody NameRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                "Bölüm adı zorunludur."
            );
        }

        var created = service.createDepartment(
            universityId,
            request.name()
        );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(created);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>>
            invalidInput(IllegalArgumentException error) {

        return ResponseEntity
            .badRequest()
            .body(Map.of(
                "message", error.getMessage()
            ));
    }

    @ExceptionHandler({
        AcademicCatalogService.DuplicateNameException.class,
        DataIntegrityViolationException.class
    })
    public ResponseEntity<Map<String, String>>
            duplicate(Exception error) {

        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(Map.of(
                "message",
                "Bu kayıt zaten mevcut veya " +
                "veritabanı kısıtlamasına aykırı."
            ));
    }
}
