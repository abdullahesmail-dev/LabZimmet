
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
class ReservationApprovalServiceTests {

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
    void shouldRejectOverlappingApproval() {

        // 1. Üniversite ve bölüm oluştur
        University university = universityRepository.save(
            new University("Approval Test University")
        );

        Department department = departmentRepository.save(
            new Department(
                "Bilgisayar Mühendisliği",
                university
            )
        );

        // 2. Ekipman ve fiziksel cihaz oluştur
        Equipment equipment = equipmentRepository.save(
            new Equipment(
                "Arduino Uno",
                "R3",
                university,
                department
            )
        );

        EquipmentUnit unit = unitRepository.save(
            new EquipmentUnit("TEST-ARD-001", equipment)
        );

        // 3. Test öğrencisi oluştur
        AppUser student = new AppUser(
            "Approval Test Student",
            "approval-test@example.com",
            "TEST_ONLY_NOT_A_PASSWORD_HASH",
            AppUser.Role.STUDENT
        );

        entityManager.persist(student);

        // 4. Çakışan iki tarih aralığı belirle
        LocalDate start = LocalDate.now().plusDays(10);

        Reservation first = reservationRepository.save(
            new Reservation(
                student,
                equipment,
                start,
                start.plusDays(2)
            )
        );

        Reservation second = reservationRepository.save(
            new Reservation(
                student,
                equipment,
                start.plusDays(1),
                start.plusDays(3)
            )
        );

Reservation third = reservationRepository.save(
    new Reservation(
        student,
        equipment,
        start.plusDays(3),
        start.plusDays(5)
    )
);

        entityManager.flush();
        entityManager.clear();

        // 5. İlk rezervasyonu onayla
        Reservation approved =
            reservationService.approveReservation(
                first.getId(),
                unit.getId()
            );

        assertEquals(
            Reservation.Status.APPROVED,
            approved.getStatus()
        );

        assertEquals(
            unit.getId(),
            approved.getEquipmentUnit().getId()
        );


Reservation approvedThird =
    reservationService.approveReservation(
        third.getId(),
        unit.getId()
    );

assertEquals(
    Reservation.Status.APPROVED,
    approvedThird.getStatus()
);

        // 6. İkinci rezervasyon çakıştığı
        // için onaylanmamalı
        assertThrows(
            IllegalStateException.class,
            () -> reservationService.approveReservation(
                second.getId(),
                unit.getId()
            )
        );
    }
}
