
package com.labzimmet.controller;

import com.labzimmet.repository.UniversityRepository;
import com.labzimmet.repository.DepartmentRepository;
import com.labzimmet.repository.EquipmentRepository;
import com.labzimmet.repository.EquipmentUnitRepository;

import com.labzimmet.service.InventoryService;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/yonetim/api")
public class AdminInventoryController {

    private final UniversityRepository universityRepository;
    private final DepartmentRepository departmentRepository;
    private final EquipmentRepository equipmentRepository;
    private final EquipmentUnitRepository unitRepository;
    private final InventoryService inventoryService;

    public AdminInventoryController(
            UniversityRepository universityRepository,
            DepartmentRepository departmentRepository,
            EquipmentRepository equipmentRepository,
            EquipmentUnitRepository unitRepository,
            InventoryService inventoryService) {

        this.universityRepository = universityRepository;
        this.departmentRepository = departmentRepository;
        this.equipmentRepository = equipmentRepository;
        this.unitRepository = unitRepository;
        this.inventoryService = inventoryService;
    }

    public record UniversityDto(
        Long id,
        String name
    ) {}

    public record DepartmentDto(
        Long id,
        String name
    ) {}

  
public record EquipmentDto(
    Long id,
    String name,
    String model,
    long stock,
    String imageUrl
) {}


    public record EquipmentCreateRequest(
        Long universityId,
        Long departmentId,
        String name,
        String model,
        Integer quantity
    ) {}

    public record StockIncreaseRequest(
        Integer quantity
    ) {}

    // ====================================
    // GET UNIVERSITIES
    // ====================================

    @GetMapping("/universiteler")
    @Transactional(readOnly = true)
    public List<UniversityDto> getUniversities() {

        return universityRepository
            .findAll(Sort.by("name"))
            .stream()
            .map(u -> new UniversityDto(
                u.getId(),
                u.getName()
            ))
            .toList();
    }

    // ====================================
    // GET DEPARTMENTS
    // ====================================

    @GetMapping("/universiteler/{id}/bolumler")
    @Transactional(readOnly = true)
    public List<DepartmentDto> getDepartments(
            @PathVariable Long id) {

        if (!universityRepository.existsById(id)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Üniversite bulunamadı."
            );
        }

        return departmentRepository
            .findByUniversity_IdOrderByNameAsc(id)
            .stream()
            .map(d -> new DepartmentDto(
                d.getId(),
                d.getName()
            ))
            .toList();
    }

    // ====================================
    // GET EQUIPMENT
    // ====================================

    @GetMapping("/bolumler/{id}/ekipmanlar")
    @Transactional(readOnly = true)
    public List<EquipmentDto> getEquipment(
            @PathVariable Long id) {

        var department = departmentRepository
            .findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Bölüm bulunamadı."
                )
            );

        Long universityId =
            department.getUniversity().getId();

        return equipmentRepository
            .findByUniversity_IdAndDepartment_IdOrderByNameAsc(
                universityId,
                id
            )
            .stream()
          
.map(e -> new EquipmentDto(
    e.getId(),
    e.getName(),
    e.getModel(),
    unitRepository.countByEquipment_Id(
        e.getId()
    ),
    e.getImageFilename() == null
        ? null
        : "/uploads/equipment/" + e.getImageFilename()
))
.toList();

    }

    // ====================================
    // CREATE EQUIPMENT
    // ====================================

    @PostMapping("/ekipmanlar")
    public ResponseEntity<InventoryService.CreatedEquipment>
            createEquipment(
                @RequestBody EquipmentCreateRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                "Ekipman bilgileri zorunludur."
            );
        }

        var created = inventoryService.createEquipment(
            request.universityId(),
            request.departmentId(),
            request.name(),
            request.model(),
            request.quantity()
        );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(created);
    }

    // ====================================
    // INCREASE EQUIPMENT STOCK
    // ====================================

    @PostMapping("/ekipmanlar/{id}/stok")
    public ResponseEntity<InventoryService.StockUpdated>
            increaseStock(
                @PathVariable Long id,
                @RequestBody StockIncreaseRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                "Stok bilgileri zorunludur."
            );
        }

        var updated = inventoryService.addStock(
            id,
            request.quantity()
        );

        return ResponseEntity.ok(updated);
    }

    // ====================================
    // VALIDATION ERRORS
    // ====================================

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(
            IllegalArgumentException exception) {

        return ResponseEntity
            .badRequest()
            .body(Map.of(
                "message",
                exception.getMessage()
            ));
    }

    // ====================================
    // DUPLICATE EQUIPMENT
    // ====================================

    @ExceptionHandler(
        InventoryService.DuplicateEquipmentException.class
    )
    public ResponseEntity<Map<String, String>> duplicateEquipment(
            InventoryService.DuplicateEquipmentException exception) {

        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(Map.of(
                "message",
                exception.getMessage()
            ));
    }
}
