
package com.labzimmet;

import com.labzimmet.entity.*;
import com.labzimmet.repository.*;
import com.labzimmet.service.ReservationService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ReservationLifecycleServiceTests {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private UniversityRepository universityRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private EquipmentUnitRepository unitRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void shouldCompleteReservationLifecycle() {

        // 1. Üniversite oluştur
        University university = universityRepository.save(
            new University("Lifecycle Test University")
        );

        // 2. Bölüm oluştur
        Department department = departmentRepository.save(
            new Department(
                "Bilgisayar Mühendisliği",
                university
            )
        );

        // 3. Ekipman oluştur
        Equipment equipment = equipmentRepository.save(
            new Equipment(
                "Arduino Uno",
                "R3",
                university,
                department
            )
        );

        // 4. Fiziksel cihaz oluştur
        EquipmentUnit unit = unitRepository.save(
            new EquipmentUnit(
                "LIFECYCLE-ARD-001",
                equipment
            )
        );

        // 5. Test öğrencisi oluştur
        AppUser student = new AppUser(
            "Lifecycle Test Student",
            "lifecycle-test@example.com",
            "TEST_ONLY_NOT_A_PASSWORD_HASH",
            AppUser.Role.STUDENT
        );

        entityManager.persist(student);
        entityManager.flush();

        Long studentId = student.getId();
        Long equipmentId = equipment.getId();
        Long unitId = unit.getId();

        LocalDate today = LocalDate.now();

        // 6. Bekleyen rezervasyon oluştur
        Reservation created =
            reservationService.createPendingReservation(
                studentId,
                equipmentId,
                today,
                today.plusDays(2)
            );

        Long reservationId = created.getId();

        entityManager.flush();
        entityManager.clear();

        // 7. PENDING durumunu doğrula
        Reservation pending = reservationRepository
            .findById(reservationId)
            .orElseThrow();

        assertEquals(
            Reservation.Status.PENDING,
            pending.getStatus()
        );

        assertNull(pending.getEquipmentUnit());

        // 8. Rezervasyonu onayla
        reservationService.approveReservation(
            reservationId,
            unitId
        );

        entityManager.flush();
        entityManager.clear();

        Reservation approved = reservationRepository
            .findById(reservationId)
            .orElseThrow();

        assertEquals(
            Reservation.Status.APPROVED,
            approved.getStatus()
        );

        assertEquals(
            unitId,
            approved.getEquipmentUnit().getId()
        );

        // 9. Cihazı öğrenciye teslim et
        reservationService.checkOutReservation(
            reservationId
        );

        entityManager.flush();
        entityManager.clear();

        Reservation checkedOut = reservationRepository
            .findById(reservationId)
            .orElseThrow();

        assertEquals(
            Reservation.Status.CHECKED_OUT,
            checkedOut.getStatus()
        );

        assertNotNull(
            checkedOut.getCheckedOutAt()
        );

        assertNull(
            checkedOut.getReturnedAt()
        );

        // 10. Cihazı iade et
        reservationService.returnReservation(
            reservationId
        );

        entityManager.flush();
        entityManager.clear();

        // 11. Veritabanından son durumu getir
        Reservation returned = reservationRepository
            .findById(reservationId)
            .orElseThrow();

        assertEquals(
            Reservation.Status.RETURNED,
            returned.getStatus()
        );

        assertNotNull(
            returned.getCheckedOutAt()
        );

        assertNotNull(
            returned.getReturnedAt()
        );

        assertEquals(
            unitId,
            returned.getEquipmentUnit().getId()
        );

        // İade zamanı teslim zamanından önce olamaz
        assertFalse(
            returned.getReturnedAt().isBefore(
                returned.getCheckedOutAt()
            )
        );

        // 12. İkinci kez iade edilemez
        assertThrows(
            IllegalStateException.class,
            () -> reservationService.returnReservation(
                reservationId
            )
        );
    }
}
