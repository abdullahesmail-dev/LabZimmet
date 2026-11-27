
package com.labzimmet.repository;

import com.labzimmet.entity.EquipmentUnit;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EquipmentUnitRepository
        extends JpaRepository<EquipmentUnit, Long> {

    // Belirli ekipmana ait fiziksel cihazlar
    List<EquipmentUnit> findByEquipment_IdOrderByInventoryCodeAsc(
        Long equipmentId
    );

    // Toplam fiziksel cihaz sayısı
    long countByEquipment_Id(Long equipmentId);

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
