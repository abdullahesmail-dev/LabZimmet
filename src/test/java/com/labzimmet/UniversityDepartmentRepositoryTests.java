
package com.labzimmet;

import com.labzimmet.entity.University;
import com.labzimmet.entity.Department;

import com.labzimmet.repository.UniversityRepository;
import com.labzimmet.repository.DepartmentRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class UniversityDepartmentRepositoryTests {

    @Autowired
    private UniversityRepository universityRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Test
    void shouldReturnDepartmentsOfSelectedUniversity() {

        // 1. İki üniversite oluştur

        University university1 =
            universityRepository.save(
                new University("Test Üniversitesi A")
            );

        University university2 =
            universityRepository.save(
                new University("Test Üniversitesi B")
            );

        // 2. Üniversitelere bölümler ekle

        departmentRepository.save(
            new Department(
                "Bilgisayar Mühendisliği",
                university1
            )
        );

        departmentRepository.save(
            new Department(
                "Makine Mühendisliği",
                university1
            )
        );

        departmentRepository.save(
            new Department(
                "İşletme",
                university2
            )
        );

        departmentRepository.flush();

        // 3. Sadece birinci üniversitenin
        // bölümlerini veritabanından getir

        List<Department> departments =
            departmentRepository
                .findByUniversity_IdOrderByNameAsc(
                    university1.getId()
                );

        // 4. Sonuçları kontrol et

        assertEquals(2, departments.size());

        assertEquals(
            "Bilgisayar Mühendisliği",
            departments.get(0).getName()
        );

        assertEquals(
            "Makine Mühendisliği",
            departments.get(1).getName()
        );

        assertTrue(
            departments.stream().allMatch(
                department ->
                    department.getUniversity()
                        .getId()
                        .equals(university1.getId())
            )
        );
    }
}
