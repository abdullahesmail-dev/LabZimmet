
package com.labzimmet.config;

import com.labzimmet.entity.University;
import com.labzimmet.entity.Department;
import com.labzimmet.entity.Equipment;
import com.labzimmet.entity.EquipmentUnit;

import com.labzimmet.repository.UniversityRepository;
import com.labzimmet.repository.DepartmentRepository;
import com.labzimmet.repository.EquipmentRepository;
import com.labzimmet.repository.EquipmentUnitRepository;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
@ConditionalOnProperty(
    name = "labzimmet.seed.demo",
    havingValue = "true"
)
public class DemoInventorySeeder implements ApplicationRunner {

    // Example university and department.
    // Change these to the intended names before seeding.
    private static final String UNIVERSITY_NAME =
        "Isparta Uygulamalı Bilimler Üniversitesi";

    private static final String DEPARTMENT_NAME =
        "Bilgisayar Mühendisliği";

    private final UniversityRepository universityRepository;
    private final DepartmentRepository departmentRepository;
    private final EquipmentRepository equipmentRepository;
    private final EquipmentUnitRepository unitRepository;
    private final TransactionTemplate transactionTemplate;

    public DemoInventorySeeder(
            UniversityRepository universityRepository,
            DepartmentRepository departmentRepository,
            EquipmentRepository equipmentRepository,
            EquipmentUnitRepository unitRepository,
            TransactionTemplate transactionTemplate) {

        this.universityRepository = universityRepository;
        this.departmentRepository = departmentRepository;
        this.equipmentRepository = equipmentRepository;
        this.unitRepository = unitRepository;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {

        transactionTemplate.executeWithoutResult(status -> {

            University university = universityRepository
                .findByNameIgnoreCase(UNIVERSITY_NAME)
                .orElseGet(() ->
                    universityRepository.save(
                        new University(UNIVERSITY_NAME)
                    )
                );

            Department department = departmentRepository
                .findByUniversity_IdOrderByNameAsc(
                    university.getId()
                )
                .stream()
                .filter(item ->
                    item.getName().equalsIgnoreCase(
                        DEPARTMENT_NAME
                    )
                )
                .findFirst()
                .orElseGet(() ->
                    departmentRepository.save(
                        new Department(
                            DEPARTMENT_NAME,
                            university
                        )
                    )
                );

            seedEquipment(
                "Raspberry Pi 5",
                "Raspberry Pi 5",
                "DEMO-RPI5-001",
                university,
                department
            );

            seedEquipment(
                "Arduino Uno",
                "Arduino Uno",
                "DEMO-ARDUINO-001",
                university,
                department
            );

            seedEquipment(
                "Osiloskop",
                "Dijital Osiloskop",
                "DEMO-OSC-001",
                university,
                department
            );

            seedEquipment(
                "3D Yazıcı",
                "FDM 3D Yazıcı",
                "DEMO-3D-001",
                university,
                department
            );

            System.out.println(
                "LabZimmet: demo inventory checked successfully."
            );
        });
    }

    private void seedEquipment(
            String name,
            String model,
            String inventoryCode,
            University university,
            Department department) {

        Equipment equipment = equipmentRepository
            .findByUniversity_IdAndDepartment_IdOrderByNameAsc(
                university.getId(),
                department.getId()
            )
            .stream()
            .filter(item ->
                item.getName().equalsIgnoreCase(name)
                && item.getModel().equalsIgnoreCase(model)
            )
            .findFirst()
            .orElseGet(() ->
                equipmentRepository.save(
                    new Equipment(
                        name,
                        model,
                        university,
                        department
                    )
                )
            );

        var existingUnit = unitRepository
            .findByInventoryCode(inventoryCode);

        if (existingUnit.isPresent()) {

            EquipmentUnit unit = existingUnit.get();

            if (!equipment.getId().equals(
                    unit.getEquipment().getId())) {

                throw new IllegalStateException(
                    "Envanter kodu başka bir cihaza ait: "
                    + inventoryCode
                );
            }

            return;
        }

        unitRepository.save(
            new EquipmentUnit(
                inventoryCode,
                equipment
            )
        );
    }
}
