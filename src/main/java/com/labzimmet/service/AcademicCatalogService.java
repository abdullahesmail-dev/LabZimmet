
package com.labzimmet.service;

import com.labzimmet.entity.University;
import com.labzimmet.entity.Department;

import com.labzimmet.repository.UniversityRepository;
import com.labzimmet.repository.DepartmentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AcademicCatalogService {

    private final UniversityRepository universityRepository;
    private final DepartmentRepository departmentRepository;

    public AcademicCatalogService(
            UniversityRepository universityRepository,
            DepartmentRepository departmentRepository) {

        this.universityRepository = universityRepository;
        this.departmentRepository = departmentRepository;
    }

    public record ItemDto(
        Long id,
        String name
    ) {}

    public static class DuplicateNameException
            extends RuntimeException {

        public DuplicateNameException(String message) {
            super(message);
        }
    }

    // Add university without affecting existing records
    @Transactional
    public ItemDto createUniversity(String name) {

        String cleanName = cleanName(name, "Üniversite");

        if (universityRepository
                .findByNameIgnoreCase(cleanName)
                .isPresent()) {

            throw new DuplicateNameException(
                "Bu üniversite zaten kayıtlı."
            );
        }

        University university = universityRepository
            .saveAndFlush(new University(cleanName));

        return new ItemDto(
            university.getId(),
            university.getName()
        );
    }

    // Add department under an existing university
    @Transactional
    public ItemDto createDepartment(
            Long universityId,
            String name) {

        if (universityId == null || universityId <= 0) {
            throw new IllegalArgumentException(
                "Geçerli bir üniversite seçin."
            );
        }

        String cleanName = cleanName(name, "Bölüm");

        University university = universityRepository
            .findByIdForUpdate(universityId)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Üniversite bulunamadı."
                )
            );

        boolean alreadyExists = departmentRepository
            .findByUniversity_IdOrderByNameAsc(universityId)
            .stream()
            .anyMatch(department ->
                department.getName().equalsIgnoreCase(
                    cleanName
                )
            );

        if (alreadyExists) {
            throw new DuplicateNameException(
                "Bu bölüm seçilen üniversitede " +
                "zaten kayıtlı."
            );
        }

        Department department = departmentRepository
            .saveAndFlush(
                new Department(cleanName, university)
            );

        return new ItemDto(
            department.getId(),
            department.getName()
        );
    }

    private String cleanName(
            String input,
            String field) {

        if (input == null) {
            throw new IllegalArgumentException(
                field + " adı zorunludur."
            );
        }

        String value = input
            .trim()
            .replaceAll("\\s+", " ");

        if (value.isEmpty() || value.length() > 160) {
            throw new IllegalArgumentException(
                field + " adı 1 ile 160 karakter " +
                "arasında olmalıdır."
            );
        }

        return value;
    }
}
