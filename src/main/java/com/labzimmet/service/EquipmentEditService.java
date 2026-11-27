
package com.labzimmet.service;

import com.labzimmet.entity.Equipment;
import com.labzimmet.repository.EquipmentRepository;
import com.labzimmet.repository.DepartmentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EquipmentEditService {

    private final EquipmentRepository equipmentRepository;
    private final DepartmentRepository departmentRepository;

    public EquipmentEditService(
            EquipmentRepository equipmentRepository,
            DepartmentRepository departmentRepository) {

        this.equipmentRepository = equipmentRepository;
        this.departmentRepository = departmentRepository;
    }

    public record EditedEquipment(
        Long id,
        String name,
        String model
    ) {}

    public static class DuplicateEquipmentException
            extends RuntimeException {

        public DuplicateEquipmentException(String message) {
            super(message);
        }
    }

    @Transactional
    public EditedEquipment updateEquipment(
            Long equipmentId,
            String name,
            String model) {

        if (equipmentId == null || equipmentId <= 0) {
            throw new IllegalArgumentException(
                "Geçerli bir ekipman seçin."
            );
        }

        if (name == null || name.isBlank()
                || model == null || model.isBlank()) {
            throw new IllegalArgumentException(
                "Ekipman adı ve model zorunludur."
            );
        }

        String cleanName = name.trim()
            .replaceAll("\\s+", " ");

        String cleanModel = model.trim()
            .replaceAll("\\s+", " ");

        if (cleanName.length() > 160
                || cleanModel.length() > 120) {
            throw new IllegalArgumentException(
                "Ekipman adı veya model çok uzun."
            );
        }

        // Read department ID without changing the equipment
        Equipment initial = equipmentRepository
            .findById(equipmentId)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Ekipman bulunamadı."
                )
            );

        Long departmentId =
            initial.getDepartment().getId();

        // Same lock order as equipment creation
        departmentRepository
            .findByIdForUpdate(departmentId)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Bölüm bulunamadı."
                )
            );

        Equipment equipment = equipmentRepository
            .findByIdForUpdate(equipmentId)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Ekipman bulunamadı."
                )
            );

        boolean unchanged =
            equipment.getName().equalsIgnoreCase(cleanName)
            && equipment.getModel().equalsIgnoreCase(cleanModel);

        if (!unchanged) {

            boolean duplicate = equipmentRepository
                .existsByDepartment_IdAndNameIgnoreCaseAndModelIgnoreCase(
                    departmentId,
                    cleanName,
                    cleanModel
                );

            if (duplicate) {
                throw new DuplicateEquipmentException(
                    "Bu bölümde aynı ekipman ve model " +
                    "zaten kayıtlı."
                );
            }
        }

        equipment.updateDetails(cleanName, cleanModel);

        equipmentRepository.saveAndFlush(equipment);

        return new EditedEquipment(
            equipment.getId(),
            equipment.getName(),
            equipment.getModel()
        );
    }
}
