
package com.labzimmet.repository;

import com.labzimmet.entity.Equipment;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EquipmentRepository
        extends JpaRepository<Equipment, Long> {

    List<Equipment>
    findByUniversity_IdAndDepartment_IdOrderByNameAsc(
        Long universityId,
        Long departmentId
    );

    boolean existsByDepartment_IdAndNameIgnoreCaseAndModelIgnoreCase(
        Long departmentId,
        String name,
        String model
    );

    // Lock equipment during stock increase
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT e
        FROM Equipment e
        WHERE e.id = :id
        """)
    Optional<Equipment> findByIdForUpdate(
        @Param("id") Long id
    );
}
