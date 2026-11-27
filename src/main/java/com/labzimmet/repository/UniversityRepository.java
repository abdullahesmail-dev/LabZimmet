
package com.labzimmet.repository;

import com.labzimmet.entity.University;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UniversityRepository
        extends JpaRepository<University, Long> {

    Optional<University> findByNameIgnoreCase(
        String name
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT u
        FROM University u
        WHERE u.id = :id
        """)
    Optional<University> findByIdForUpdate(
        @Param("id") Long id
    );
}
