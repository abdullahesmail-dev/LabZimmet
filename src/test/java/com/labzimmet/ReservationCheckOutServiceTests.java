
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
class ReservationCheckOutServiceTests {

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
    void shouldCheckOutApprovedReservationOnlyOnce() {

        // 1. Üniversite oluştur
        University university = universityRepository.save(
            new University("Checkout Test University")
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
                "CHECKOUT-ARD-001",
                equipment
            )
        );

        // 5. Öğrenci oluştur
        AppUser student = new AppUser(
            "Checkout Test Student",
            "checkout-test@example.com",
            "TEST_ONLY_NOT_A_PASSWORD_HASH",
            AppUser.Role.STUDENT
        );

        entityManager.persist(student);

        // 6. Bugünden başlayan rezervasyon oluştur
        LocalDate today = LocalDate.now();

        Reservation reservation = reservationRepository.save(
            new Reservation(
                student,
                equipment,
                today,
                today.plusDays(2)
            )
        );

        Long reservationId = reservation.getId();
        Long unitId = unit.getId();

        entityManager.flush();
        entityManager.clear();

        // 7. Rezervasyonu onayla
        reservationService.approveReservation(
            reservationId,
            unitId
        );

        // 8. Cihazı öğrenciye teslim et
        reservationService.checkOutReservation(
            reservationId
        );

        entityManager.flush();
        entityManager.clear();

        // 9. Veritabanından tekrar oku
        Reservation saved = reservationRepository
            .findById(reservationId)
            .orElseThrow();

        // 10. Durumu ve teslim zamanını doğrula
        assertEquals(
            Reservation.Status.CHECKED_OUT,
            saved.getStatus()
        );

        assertEquals(
            unitId,
            saved.getEquipmentUnit().getId()
        );

        assertNotNull(saved.getCheckedOutAt());

        // 11. Aynı rezervasyon ikinci kez teslim edilemez
        assertThrows(
            IllegalStateException.class,
            () -> reservationService.checkOutReservation(
                reservationId
            )
        );
    }
}
