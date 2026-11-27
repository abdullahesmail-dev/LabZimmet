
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
class ReservationRejectionServiceTests {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private UniversityRepository universityRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void shouldRejectPendingReservation() {

        // Üniversite ve bölüm oluştur
        University university = universityRepository.save(
            new University("Rejection Test University")
        );

        Department department = departmentRepository.save(
            new Department("Bilgisayar Mühendisliği", university)
        );

        // Ekipman oluştur
        Equipment equipment = equipmentRepository.save(
            new Equipment(
                "Arduino Uno",
                "R3",
                university,
                department
            )
        );

        // Test öğrencisi oluştur
        AppUser student = new AppUser(
            "Rejection Test Student",
            "rejection-test@example.com",
            "TEST_ONLY_NOT_A_PASSWORD_HASH",
            AppUser.Role.STUDENT
        );

        entityManager.persist(student);

        // Bekleyen rezervasyon oluştur
        LocalDate start = LocalDate.now().plusDays(5);

        Reservation reservation = reservationRepository.save(
            new Reservation(
                student,
                equipment,
                start,
                start.plusDays(2)
            )
        );

        Long reservationId = reservation.getId();

        entityManager.flush();
        entityManager.clear();

        // Rezervasyonu reddet
        reservationService.rejectReservation(reservationId);

        entityManager.flush();
        entityManager.clear();

        // Veritabanından tekrar oku
        Reservation saved = reservationRepository
            .findById(reservationId)
            .orElseThrow();

        assertEquals(
            Reservation.Status.REJECTED,
            saved.getStatus()
        );

        assertNull(saved.getEquipmentUnit());

        // Aynı rezervasyon ikinci kez reddedilemez
        assertThrows(
            IllegalStateException.class,
            () -> reservationService.rejectReservation(
                reservationId
            )
        );
    }


@Test
void shouldNotRejectApprovedReservation() {

    // Üniversite ve bölüm oluştur
    University university = universityRepository.save(
        new University("Approved Rejection Test University")
    );

    Department department = departmentRepository.save(
        new Department("Bilgisayar Mühendisliği", university)
    );

    // Ekipman oluştur
    Equipment equipment = equipmentRepository.save(
        new Equipment(
            "Arduino Uno",
            "R3",
            university,
            department
        )
    );

    // Fiziksel cihaz oluştur
    EquipmentUnit unit = new EquipmentUnit(
        "REJ-APP-001",
        equipment
    );

    entityManager.persist(unit);

    // Test öğrencisi oluştur
    AppUser student = new AppUser(
        "Approved Test Student",
        "approved-rejection@example.com",
        "TEST_ONLY_NOT_A_PASSWORD_HASH",
        AppUser.Role.STUDENT
    );

    entityManager.persist(student);

    // Bekleyen rezervasyon oluştur
    LocalDate start = LocalDate.now().plusDays(10);

    Reservation reservation = reservationRepository.save(
        new Reservation(
            student,
            equipment,
            start,
            start.plusDays(2)
        )
    );

    entityManager.flush();

    Long reservationId = reservation.getId();
    Long unitId = unit.getId();

    entityManager.clear();

    // Rezervasyonu onayla
    reservationService.approveReservation(
        reservationId,
        unitId
    );

    entityManager.flush();
    entityManager.clear();

    // Onaylandığını doğrula
    Reservation approved = reservationRepository
        .findById(reservationId)
        .orElseThrow();

    assertEquals(
        Reservation.Status.APPROVED,
        approved.getStatus()
    );

    // Onaylanmış rezervasyon reddedilemez
    assertThrows(
        IllegalStateException.class,
        () -> reservationService.rejectReservation(
            reservationId
        )
    );
}

}
