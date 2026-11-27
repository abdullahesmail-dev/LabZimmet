
package com.labzimmet;

import com.labzimmet.entity.*;
import com.labzimmet.repository.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class EquipmentRepositoryTests {

    @Autowired
    private UniversityRepository universityRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Test
    void shouldReturnEquipmentForSelectedDepartment() {

        University university = universityRepository.save(
            new University("Test Equipment University")
        );

        Department computer = departmentRepository.save(
            new Department("Bilgisayar Mühendisliği", university)
        );

        Department electrical = departmentRepository.save(
            new Department("Elektrik Mühendisliği", university)
        );

        equipmentRepository.save(
            new Equipment("Arduino Uno", "R3", university, computer)
        );

        equipmentRepository.save(
            new Equipment("Raspberry Pi 5", "8GB", university, computer)
        );

        equipmentRepository.save(
            new Equipment("Osiloskop", "DS1054Z", university, electrical)
        );

        equipmentRepository.flush();

        List<Equipment> result = equipmentRepository
            .findByUniversity_IdAndDepartment_IdOrderByNameAsc(
                university.getId(),
                computer.getId()
            );

        assertEquals(2, result.size());

        assertEquals("Arduino Uno", result.get(0).getName());
        assertEquals("Raspberry Pi 5", result.get(1).getName());

        assertTrue(result.stream().allMatch(
            equipment -> equipment.getDepartment()
                .getId().equals(computer.getId())
        ));
    }
}
