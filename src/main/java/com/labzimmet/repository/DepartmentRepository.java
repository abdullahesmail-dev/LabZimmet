
package com.labzimmet.repository;

import com.labzimmet.entity.Department;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DepartmentRepository
        extends JpaRepository<Department, Long> {

    List<Department> findByUniversity_IdOrderByNameAsc(
        Long universityId
    );

    // Lock department when creating equipment
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT d
        FROM Department d
        WHERE d.id = :id
        """)
    Optional<Department> findByIdForUpdate(
        @Param("id") Long id
    );
}
