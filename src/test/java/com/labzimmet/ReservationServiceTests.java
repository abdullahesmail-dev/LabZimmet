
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ReservationServiceTests {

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
    void shouldCreatePendingReservation() {

        // Üniversite oluştur
        University university = universityRepository.save(
            new University("Service Test University")
        );

        // Bölüm oluştur
        Department department = departmentRepository.save(
            new Department("Bilgisayar Mühendisliği", university)
        );

        // Ekipman oluştur
        Equipment equipment = equipmentRepository.save(
            new Equipment("Arduino Uno", "R3", university, department)
        );

        // Fiziksel cihaz oluştur
        unitRepository.save(
            new EquipmentUnit("SERVICE-ARD-001", equipment)
        );

        // Test öğrencisini kaydet
        AppUser student = new AppUser(
            "Test Öğrencisi",
            "service-student@example.com",
            "TEST_ONLY_NOT_A_PASSWORD_HASH",
            AppUser.Role.STUDENT
        );

        entityManager.persist(student);
        entityManager.flush();

        LocalDate startDate = LocalDate.now().plusDays(5);
        LocalDate endDate = LocalDate.now().plusDays(7);

        // Service üzerinden rezervasyon oluştur
        Reservation reservation =
            reservationService.createPendingReservation(
                student.getId(),
                equipment.getId(),
                startDate,
                endDate
            );

        assertNotNull(reservation.getId());

        // Veritabanına yaz ve yeniden oku
        entityManager.flush();
        entityManager.clear();

        List<Reservation> results =
            reservationRepository
                .findByStudent_IdOrderByCreatedAtDesc(
                    student.getId()
                );

        assertEquals(1, results.size());

        Reservation saved = results.get(0);

        assertEquals(
            Reservation.Status.PENDING,
            saved.getStatus()
        );

        assertEquals(startDate, saved.getStartDate());
        assertEquals(endDate, saved.getEndDate());

        assertEquals(
            equipment.getId(),
            saved.getEquipment().getId()
        );

        assertNull(saved.getEquipmentUnit());
        assertNotNull(saved.getCreatedAt());
    }

    @Test
    void shouldRejectPastReservationDate() {

        LocalDate yesterday = LocalDate.now().minusDays(1);
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        // Geçmiş tarihli isteğin reddedilmesi gerekir
        assertThrows(
            IllegalArgumentException.class,
            () -> reservationService.createPendingReservation(
                1L,
                1L,
                yesterday,
                tomorrow
            )
        );
    }
}
