
package com.labzimmet.controller;

import com.labzimmet.service.EquipmentEditService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/yonetim/api/ekipmanlar")
public class EquipmentEditController {

    private final EquipmentEditService service;

    public EquipmentEditController(
            EquipmentEditService service) {

        this.service = service;
    }

    public record EditRequest(
        String name,
        String model
    ) {}

    @PutMapping("/{equipmentId}")
    public EquipmentEditService.EditedEquipment
            update(
                @PathVariable Long equipmentId,
                @RequestBody EditRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                "Ekipman bilgileri zorunludur."
            );
        }

        return service.updateEquipment(
            equipmentId,
            request.name(),
            request.model()
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>>
            invalidInput(IllegalArgumentException error) {

        return ResponseEntity
            .badRequest()
            .body(Map.of(
                "message",
                error.getMessage()
            ));
    }

    @ExceptionHandler(
        EquipmentEditService.DuplicateEquipmentException.class
    )
    public ResponseEntity<Map<String, String>>
            duplicate(
                EquipmentEditService.DuplicateEquipmentException error) {

        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(Map.of(
                "message",
                error.getMessage()
            ));
    }
}
