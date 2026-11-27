
package com.labzimmet.service;

import com.labzimmet.entity.Department;
import com.labzimmet.entity.Equipment;
import com.labzimmet.entity.EquipmentUnit;

import com.labzimmet.repository.DepartmentRepository;
import com.labzimmet.repository.EquipmentRepository;
import com.labzimmet.repository.EquipmentUnitRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class InventoryService {

    private static final int MAX_PER_REQUEST = 100;
    private static final int MAX_UNITS_PER_TYPE = 999;

    private final DepartmentRepository departmentRepository;
    private final EquipmentRepository equipmentRepository;
    private final EquipmentUnitRepository unitRepository;

    public InventoryService(
            DepartmentRepository departmentRepository,
            EquipmentRepository equipmentRepository,
            EquipmentUnitRepository unitRepository) {

        this.departmentRepository = departmentRepository;
        this.equipmentRepository = equipmentRepository;
        this.unitRepository = unitRepository;
    }

    public record CreatedEquipment(
        Long id,
        String name,
        String model,
        int stock
    ) {}

    public record StockUpdated(
        Long id,
        String name,
        int addedQuantity,
        long totalStock
    ) {}

    public static class DuplicateEquipmentException
            extends RuntimeException {

        public DuplicateEquipmentException(String message) {
            super(message);
        }
    }

    // ====================================
    // CREATE NEW EQUIPMENT
    // ====================================

    @Transactional
    public CreatedEquipment createEquipment(
            Long universityId,
            Long departmentId,
            String name,
            String model,
            Integer quantity) {

        if (universityId == null || departmentId == null) {
            throw new IllegalArgumentException(
                "Üniversite ve bölüm seçilmelidir."
            );
        }

        validateQuantity(quantity);

        String cleanName = normalizeText(name);
        String cleanModel = normalizeText(model);

        if (cleanName.isEmpty() || cleanName.length() > 160) {
            throw new IllegalArgumentException(
                "Ekipman adı 1 ile 160 karakter arasında olmalıdır."
            );
        }

        if (cleanModel.isEmpty() || cleanModel.length() > 120) {
            throw new IllegalArgumentException(
                "Model 1 ile 120 karakter arasında olmalıdır."
            );
        }

        Department department = departmentRepository
            .findByIdForUpdate(departmentId)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Bölüm bulunamadı."
                )
            );

        if (!department.getUniversity().getId()
                .equals(universityId)) {

            throw new IllegalArgumentException(
                "Seçilen bölüm bu üniversiteye ait değil."
            );
        }

        boolean duplicate = equipmentRepository
            .existsByDepartment_IdAndNameIgnoreCaseAndModelIgnoreCase(
                departmentId,
                cleanName,
                cleanModel
            );

        if (duplicate) {
            throw new DuplicateEquipmentException(
                "Bu ekipman ve model zaten kayıtlı. " +
                "Stok Artır seçeneğini kullanın."
            );
        }

        Equipment equipment = new Equipment(
            cleanName,
            cleanModel,
            department.getUniversity(),
            department
        );

        equipmentRepository.saveAndFlush(equipment);

        List<EquipmentUnit> units = new ArrayList<>();

        for (int number = 1; number <= quantity; number++) {

            String inventoryCode = formatInventoryCode(
                equipment.getId(),
                number
            );

            units.add(
                new EquipmentUnit(
                    inventoryCode,
                    equipment
                )
            );
        }

        unitRepository.saveAllAndFlush(units);

        return new CreatedEquipment(
            equipment.getId(),
            equipment.getName(),
            equipment.getModel(),
            quantity
        );
    }

    // ====================================
    // INCREASE EXISTING STOCK
    // ====================================

    @Transactional
    public StockUpdated addStock(
            Long equipmentId,
            Integer quantity) {

        if (equipmentId == null) {
            throw new IllegalArgumentException(
                "Ekipman seçilmelidir."
            );
        }

        validateQuantity(quantity);

        // Lock the equipment row first.
        Equipment equipment = equipmentRepository
            .findByIdForUpdate(equipmentId)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Ekipman bulunamadı."
                )
            );

        // Read the physical units after acquiring the lock.
        List<EquipmentUnit> existingUnits = unitRepository
            .findByEquipment_IdOrderByInventoryCodeAsc(
                equipmentId
            );

        if (existingUnits.size() + quantity >
                MAX_UNITS_PER_TYPE) {

            throw new IllegalArgumentException(
                "Bir ekipman türü en fazla 999 " +
                "fiziksel cihaz içerebilir."
            );
        }

        // Old DEMO-* inventory codes are preserved.
        // Generate the next number from existing LZ codes.
        int largestSequence = findLargestSequence(
            equipmentId,
            existingUnits
        );

        if (largestSequence + quantity >
                MAX_UNITS_PER_TYPE) {

            throw new IllegalArgumentException(
                "Bu ekipman için yeni envanter " +
                "kodu oluşturulamaz. " +
                "999 sınırına ulaşıldı."
            );
        }

        List<EquipmentUnit> newUnits =
            new ArrayList<>();

        for (int i = 1; i <= quantity; i++) {

            int nextNumber = largestSequence + i;

            String inventoryCode = formatInventoryCode(
                equipmentId,
                nextNumber
            );

            newUnits.add(
                new EquipmentUnit(
                    inventoryCode,
                    equipment
                )
            );
        }

        // All new physical units are saved together.
        unitRepository.saveAllAndFlush(newUnits);

        long totalStock =
            existingUnits.size() + newUnits.size();

        return new StockUpdated(
            equipmentId,
            equipment.getName(),
            quantity,
            totalStock
        );
    }

    // ====================================
    // INVENTORY CODE GENERATOR
    // ====================================

    private int findLargestSequence(
            Long equipmentId,
            List<EquipmentUnit> units) {

        String prefix = String.format(
            Locale.ROOT,
            "LZ-%05d-",
            equipmentId
        );

        int largest = 0;

        for (EquipmentUnit unit : units) {

            String code = unit.getInventoryCode();

            if (!code.startsWith(prefix)) {
                continue;
            }

            String suffix = code.substring(
                prefix.length()
            );

            if (!suffix.matches("[0-9]{3}")) {
                continue;
            }

            int number = Integer.parseInt(suffix);

            if (number > largest) {
                largest = number;
            }
        }

        return largest;
    }

    private String formatInventoryCode(
            Long equipmentId,
            int sequence) {

        return String.format(
            Locale.ROOT,
            "LZ-%05d-%03d",
            equipmentId,
            sequence
        );
    }

    // ====================================
    // VALIDATION
    // ====================================

    private void validateQuantity(Integer quantity) {

        if (quantity == null ||
                quantity < 1 ||
                quantity > MAX_PER_REQUEST) {

            throw new IllegalArgumentException(
                "Adet 1 ile 100 arasında olmalıdır."
            );
        }
    }

    private String normalizeText(String value) {

        if (value == null) {
            return "";
        }

        return value.trim().replaceAll("\\s+", " ");
    }
}
