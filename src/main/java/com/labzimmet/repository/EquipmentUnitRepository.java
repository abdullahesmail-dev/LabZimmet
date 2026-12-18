
package com.labzimmet.repository;

import com.labzimmet.entity.EquipmentUnit;
import com.labzimmet.entity.Reservation;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Collection;
import java.time.LocalDate;

public interface EquipmentUnitRepository
        extends JpaRepository<EquipmentUnit, Long> {

    // Belirli ekipmana ait fiziksel cihazlar
    List<EquipmentUnit> findByEquipment_IdOrderByInventoryCodeAsc(
        Long equipmentId
    );

    // Toplam fiziksel cihaz sayısı
    long countByEquipment_Id(Long equipmentId);

    @Query("""
        SELECT u.equipment.id, COUNT(u.id)
        FROM EquipmentUnit u
        WHERE u.equipment.id IN :equipmentIds
        GROUP BY u.equipment.id
        """)
    List<Object[]> countUnitsByEquipmentIds(
        @Param("equipmentIds") Collection<Long> equipmentIds
    );

    // Units free today, excluding active approved reservations and
    // every unit that has not yet been returned after checkout.
    @Query("""
        SELECT u.equipment.id, COUNT(u.id)
        FROM EquipmentUnit u
        WHERE u.equipment.id IN :equipmentIds
          AND NOT EXISTS (
              SELECT r.id
              FROM Reservation r
              WHERE r.equipmentUnit = u
                AND (
                    r.status = :checkedOutStatus
                    OR (
                        r.status = :approvedStatus
                        AND r.startDate <= :today
                        AND r.endDate >= :today
                    )
                )
          )
        GROUP BY u.equipment.id
        """)
    List<Object[]> findAvailableUnitCounts(
        @Param("equipmentIds") Collection<Long> equipmentIds,
        @Param("today") LocalDate today,
        @Param("approvedStatus") Reservation.Status approvedStatus,
        @Param("checkedOutStatus") Reservation.Status checkedOutStatus
    );

    @Query("""
        SELECT COUNT(u.id)
        FROM EquipmentUnit u
        WHERE u.equipment.id = :equipmentId
          AND NOT EXISTS (
              SELECT r.id
              FROM Reservation r
              WHERE r.equipmentUnit = u
                AND (
                    (
                        r.status = :approvedStatus
                        AND r.startDate <= :endDate
                        AND r.endDate >= :startDate
                    )
                    OR (
                        r.status = :checkedOutStatus
                        AND (
                            r.endDate >= :startDate
                            OR r.endDate < :today
                        )
                    )
                )
          )
        """)
    long countAvailableUnitsForDateRange(
        @Param("equipmentId") Long equipmentId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("today") LocalDate today,
        @Param("approvedStatus") Reservation.Status approvedStatus,
        @Param("checkedOutStatus") Reservation.Status checkedOutStatus
    );

    @Query("""
        SELECT COUNT(r.id)
        FROM Reservation r
        WHERE r.equipmentUnit.id = :equipmentUnitId
          AND (
              (
                  r.status = :approvedStatus
                  AND r.startDate <= :endDate
                  AND r.endDate >= :startDate
              )
              OR (
                  r.status = :checkedOutStatus
                  AND (
                      r.endDate >= :startDate
                      OR r.endDate < :today
                  )
              )
          )
        """)
    long countUnavailableReservationsForUnitAndDateRange(
        @Param("equipmentUnitId") Long equipmentUnitId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("today") LocalDate today,
        @Param("approvedStatus") Reservation.Status approvedStatus,
        @Param("checkedOutStatus") Reservation.Status checkedOutStatus
    );

    // Envanter koduyla cihaz bul
    Optional<EquipmentUnit> findByInventoryCode(
        String inventoryCode
    );

    // Rezervasyon onayı sırasında cihazı kilitle
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT u
        FROM EquipmentUnit u
        WHERE u.id = :id
        """)
    Optional<EquipmentUnit> findByIdForUpdate(
        @Param("id") Long id
    );
}
