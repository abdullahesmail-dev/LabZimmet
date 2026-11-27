
package com.labzimmet;

import com.labzimmet.entity.*;
import com.labzimmet.repository.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class EquipmentUnitRepositoryTests {

    @Autowired
    private UniversityRepository universityRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private EquipmentUnitRepository unitRepository;

    @Test
    void shouldSaveCountAndProtectInventoryUnits() {

        // 1. Üniversite oluştur
        University university = universityRepository.save(
            new University("Test Inventory University")
        );

        // 2. Bölüm oluştur
        Department department = departmentRepository.save(
            new Department("Bilgisayar Mühendisliği", university)
        );

        // 3. Ekipman türü oluştur
        Equipment equipment = equipmentRepository.save(
            new Equipment(
                "Arduino Uno",
                "R3",
                university,
                department
            )
        );

        // 4. Üç fiziksel cihaz kaydet
        unitRepository.save(
            new EquipmentUnit("ARD-001", equipment)
        );

        unitRepository.save(
            new EquipmentUnit("ARD-002", equipment)
        );

        unitRepository.save(
            new EquipmentUnit("ARD-003", equipment)
        );

        unitRepository.flush();

        // 5. Stok sayısını kontrol et
        long count = unitRepository.countByEquipment_Id(
            equipment.getId()
        );

        assertEquals(3, count);

        // 6. Kayıtlı cihazları getir
        List<EquipmentUnit> units = unitRepository
            .findByEquipment_IdOrderByInventoryCodeAsc(
                equipment.getId()
            );

        assertEquals(3, units.size());
        assertEquals("ARD-001", units.get(0).getInventoryCode());
        assertEquals("ARD-003", units.get(2).getInventoryCode());

        // 7. Envanter koduyla cihaz bul
        assertTrue(
            unitRepository.findByInventoryCode("ARD-002")
                .isPresent()
        );

        // 8. Aynı kodun tekrar kaydedilmesini engelle
        assertThrows(
            DataIntegrityViolationException.class,
            () -> unitRepository.saveAndFlush(
                new EquipmentUnit("ARD-001", equipment)
            )
        );
    }
}
