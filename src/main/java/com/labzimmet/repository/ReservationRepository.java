
package com.labzimmet.repository;

import com.labzimmet.entity.Reservation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface ReservationRepository
        extends JpaRepository<Reservation, Long> {

    // Student's own reservations
    @EntityGraph(attributePaths = {"equipment"})
    List<Reservation> findByStudent_IdOrderByCreatedAtDesc(
        Long studentId
    );

    // Reservations by status
    // Load the student and equipment for admin display
    @EntityGraph(attributePaths = {
        "student",
        "equipment"
    })
    List<Reservation> findByStatusOrderByCreatedAtAsc(
        Reservation.Status status
    );

    // Check overlapping reservations
    @Query("""
        SELECT COUNT(r)
        FROM Reservation r
        WHERE r.equipmentUnit.id = :unitId
          AND r.status IN :statuses
          AND r.startDate <= :endDate
          AND r.endDate >= :startDate
        """)
    long countOverlappingReservations(
        @Param("unitId") Long unitId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("statuses")
        Collection<Reservation.Status> statuses
    );

    // Başka bir öğrencinin üzerinde bulunan
    // fiziksel cihazı kontrol eder.
    @Query("""
        SELECT COUNT(r)
        FROM Reservation r
        WHERE r.equipmentUnit.id = :unitId
          AND r.status = :status
          AND r.id <> :reservationId
        """)
    long countOtherOpenCheckouts(
        @Param("unitId") Long unitId,
        @Param("reservationId") Long reservationId,
        @Param("status") Reservation.Status status
    );

}
